package com.utkarshkabra.mangalsarthi.data

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.AggregateSource
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import com.utkarshkabra.mangalsarthi.BuildConfig
import com.utkarshkabra.mangalsarthi.reminders.ChangeAlerts
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import java.util.Date

/**
 * Live sync: an occasion's plan kept on Firebase (Mumbai) so every member's phone sees changes at once.
 *
 * Privacy: every value is locked (AES-256-GCM) on the phone with the occasion's own key before it is sent.
 * The key travels only inside the WhatsApp invite links and stays on members' phones, so the server holds
 * scrambled text it cannot read. Only the shape is visible: how many items there are and which fields changed.
 *
 * Who may do what is decided by two secrets, also inside the links: the editor link lets a phone edit,
 * the view link only lets it read. The server's rules (firebase/firestore.rules) check them when a phone joins.
 *
 * Each item (event, duty, person, vendor) is one document; each field is locked separately and only the
 * fields that changed are sent. So when two people edit different fields of the same duty, both changes stay;
 * when they edit the same field, the later one wins.
 */
object Live {
    @Serializable
    data class Info(
        /** The occasion's lock key. Never sent to the server. */
        val key: String,
        /** "e" can edit, "v" can only view. */
        val role: String,
        /** Secret in the editor link (editors only). */
        val edit: String = "",
        /** Secret in the view link. */
        val view: String = "",
        /** This phone made the occasion live. */
        val owner: Boolean = false,
    )

    private const val OCC = "occ"
    private const val ITEMS = "items"
    private const val MEMBERS = "members"
    private const val KEYS = "keys"
    private const val STATUS = "status"

    // The background check: everything once a day, only what changed in between.
    private const val FULL_EVERY_MS = 24 * 60 * 60_000L
    private const val SETTLE_MS = 3 * 60_000L
    private const val MARGIN_MS = 5 * 60_000L
    const val EDIT = "e"
    const val VIEW = "v"

    private val _links = MutableStateFlow<Map<String, Info>>(emptyMap())
    /** Occasions this phone follows live, with their keys and role. */
    val links: StateFlow<Map<String, Info>> = _links.asStateFlow()

    private val _synced = MutableStateFlow<Set<String>>(emptySet())
    /** Live occasions whose latest copy came from the server, with nothing waiting to be sent. */
    val synced: StateFlow<Set<String>> = _synced.asStateFlow()

    /**
     * What one member reports about themselves: when they last tapped "seen", the samagri they ticked
     * and the status of their duties. Only that member can write it; only editors can read it.
     */
    @Serializable
    data class MemberStatus(
        @SerialName("p") val person: String = "",
        @SerialName("s") val seenAt: Long = 0,
        @SerialName("t") val ticks: Map<String, List<String>> = emptyMap(),
        @SerialName("st") val states: Map<String, String> = emptyMap(),
        @SerialName("sa") val stateAt: Map<String, Long> = emptyMap(),
    )

    private val _statuses = MutableStateFlow<Map<String, Map<String, MemberStatus>>>(emptyMap())
    /** For editors: occasion id to (person id to what that person reported). */
    val statuses: StateFlow<Map<String, Map<String, MemberStatus>>> = _statuses.asStateFlow()

    private lateinit var appContext: Context
    private var db: FirebaseFirestore? = null
    private var auth: FirebaseAuth? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val listeners = HashMap<String, List<ListenerRegistration>>()
    private val metaSnaps = HashMap<String, DocumentSnapshot>()
    private val itemSnaps = HashMap<String, QuerySnapshot>()

    /** False in a build without the Firebase settings: then the app works as before, phone-only. */
    val available: Boolean get() = db != null

    fun isLive(occId: String): Boolean = occId in _links.value
    fun role(occId: String): String? = _links.value[occId]?.role

    fun init(context: Context) {
        appContext = context.applicationContext
        _links.value = runCatching { AppJson.decodeFromString(linksSerializer, Prefs.liveJson) }.getOrDefault(emptyMap())
        if (BuildConfig.FB_APP_ID.isBlank()) return
        runCatching {
            val options = FirebaseOptions.Builder()
                .setApiKey(BuildConfig.FB_API_KEY)
                .setApplicationId(BuildConfig.FB_APP_ID)
                .setProjectId(BuildConfig.FB_PROJECT_ID)
                .build()
            val app = FirebaseApp.initializeApp(context, options)
            db = FirebaseFirestore.getInstance(app)
            auth = FirebaseAuth.getInstance(app)
        }
        ensureStarted()
    }

    /** Starts listening to every live occasion that is not listened to yet (called at start and whenever the app comes back). */
    fun ensureStarted() {
        if (db == null || _links.value.keys.all { it in listeners }) return
        scope.launch {
            if (runCatching { signIn() }.isFailure) return@launch
            _links.value.keys.forEach { listen(it) }
        }
    }

    // ---------- Going live, joining, leaving ----------

    enum class Problem { NOT_SET_UP, OFFLINE, REFUSED, BAD_LINK }

    class LiveException(val problem: Problem) : Exception(problem.name)

    /** Puts this occasion on the server and makes this phone its owner. Needs the internet. */
    suspend fun goLive(o: Occasion): Result<Info> = runCatching {
        if (o.sample) throw LiveException(Problem.REFUSED)
        val d = db ?: throw LiveException(Problem.NOT_SET_UP)
        _links.value[o.id]?.let { return@runCatching it }
        val uid = online { signIn() }
        val info = Info(LiveCrypto.random(32), EDIT, edit = LiveCrypto.random(18), view = LiveCrypto.random(18), owner = true)
        val ref = d.collection(OCC).document(o.id)
        online { ref.set(mapOf("o" to uid, "c" to FieldValue.serverTimestamp()), SetOptions.merge()).await() }
        online { ref.collection(KEYS).document("k").set(mapOf("e" to info.edit, "v" to info.view)).await() }
        online { ref.collection(MEMBERS).document(uid).set(mapOf("r" to EDIT, "s" to info.edit)).await() }
        save(o.id, info)
        push(null, Repo.get(o.id) ?: o)
        listen(o.id)
        info
    }.recoverCatching { throw translate(it) }

    /** Joins an occasion from an invite link. Needs the internet once; after that it also works offline. */
    suspend fun join(occId: String, role: String, key: String, edit: String, view: String): Result<Unit> = runCatching {
        val d = db ?: throw LiveException(Problem.NOT_SET_UP)
        if (key.isBlank() || (role == EDIT && edit.isBlank()) || (role == VIEW && view.isBlank())) throw LiveException(Problem.BAD_LINK)
        val existing = _links.value[occId]
        // A view link never takes away editing from a phone that already has it.
        if (existing != null && (existing.role == EDIT || role == VIEW)) {
            ensureStarted()
            return@runCatching
        }
        val uid = online { signIn() }
        val secret = if (role == EDIT) edit else view
        online { d.collection(OCC).document(occId).collection(MEMBERS).document(uid).set(mapOf("r" to role, "s" to secret)).await() }
        save(occId, Info(key, role, edit = if (role == EDIT) edit else "", view = view))
        listen(occId)
    }.recoverCatching { throw translate(it) }

    /** Stops following an occasion on this phone (when it is deleted here). The plan stays for the others. */
    fun forget(occId: String) {
        listeners.remove(occId)?.forEach { it.remove() }
        metaSnaps.remove(occId)
        itemSnaps.remove(occId)
        _statuses.value = _statuses.value - occId
        if (occId in _links.value) save(occId, null)
    }

    /** Leaves a live occasion: this phone is no longer a member, and its own status is removed. */
    fun leave(occId: String) {
        val uid = auth?.currentUser?.uid
        val d = db
        if (d != null && uid != null && occId in _links.value) {
            val ref = d.collection(OCC).document(occId)
            runCatching { ref.collection(STATUS).document(uid).delete() }
            runCatching { ref.collection(MEMBERS).document(uid).delete() }
        }
        forget(occId)
    }

    /** True when this phone made the occasion live, so it may remove it from the server for everyone. */
    fun isOwner(occId: String): Boolean = _links.value[occId]?.owner == true

    /**
     * The owner takes the live copy off the server for everyone: every item, every member's status,
     * the link secrets and the member list. Each member keeps the copy already on their phone; it just
     * stops updating. Stops following at once on this phone; the deleting goes on in the background.
     * Anything it cannot delete (no internet) stays on the server, still locked and unreadable.
     */
    fun removeFromServer(occId: String) {
        val d = db ?: return
        if (!isOwner(occId)) return
        forget(occId)
        scope.launch {
            runCatching {
                val uid = online { signIn() }
                val ref = d.collection(OCC).document(occId)
                // Items first, while this phone is still an editor member (the rules check that).
                val items = online { ref.collection(ITEMS).get().await() }.documents
                items.chunked(400).forEach { part ->
                    val batch = d.batch()
                    part.forEach { batch.delete(it.reference) }
                    online { batch.commit().await() }
                }
                val statuses = runCatching { online { ref.collection(STATUS).get().await() }.documents }.getOrDefault(emptyList())
                statuses.forEach { doc -> runCatching { online { doc.reference.delete().await() } } }
                runCatching { online { ref.collection(KEYS).document("k").delete().await() } }
                val members = online { ref.collection(MEMBERS).get().await() }.documents
                members.filter { it.id != uid }.forEach { doc -> runCatching { online { doc.reference.delete().await() } } }
                runCatching { online { ref.collection(MEMBERS).document(uid).delete().await() } }
                online { ref.delete().await() }
            }
        }
    }

    // ---------- Each member's own status: seen, ticks, duty status ----------

    private val _seenVersion = MutableStateFlow(0)
    /** Changes whenever "seen" is recorded on this phone, so the screen can update. */
    val seenVersion: StateFlow<Int> = _seenVersion.asStateFlow()

    /** "देख लिया": the person has seen the latest changes to their duties. Shown to the organiser. */
    fun markSeen(occId: String) {
        val latest = Repo.get(occId)?.let { o -> o.personByPhone(Prefs.profile.value.phone)?.let { lastChangeFor(o, it.id) } } ?: 0L
        Prefs.setSeenAt(occId, maxOf(System.currentTimeMillis(), latest))
        _seenVersion.value++
        publishStatus(occId)
    }

    /** After your own edit there is nothing new for you to see; nothing is sent. */
    fun noteSeenLocally(occId: String) {
        if (occId !in _links.value) return
        Prefs.setSeenAt(occId, maxOf(Prefs.seenAt(occId), System.currentTimeMillis()))
        _seenVersion.value++
    }

    /** "हो गया" / "रास्ते में" / "मदद चाहिए" for one of your duties. */
    fun setDutyState(occId: String, dutyId: String, state: String) {
        Prefs.setDutyState(dutyId, state, System.currentTimeMillis())
        publishStatus(occId)
    }

    /** The newest change to any duty of this person (0 if none is known). */
    fun lastChangeFor(o: Occasion, personId: String): Long =
        o.allDuties().filter { personId in it.second.personIds }.maxOfOrNull { it.second.changedAt } ?: 0L

    /** Sends this phone's own status for the occasion, locked like the plan. */
    fun publishStatus(occId: String) {
        val d = db ?: return
        val info = _links.value[occId] ?: return
        val uid = auth?.currentUser?.uid ?: return
        val o = Repo.get(occId) ?: return
        val me = o.personByPhone(Prefs.profile.value.phone) ?: return
        val myDuties = o.allDuties().map { it.second }.filter { me.id in it.personIds }
        val status = MemberStatus(
            person = me.id,
            seenAt = Prefs.seenAt(occId),
            ticks = myDuties.associate { it.id to Prefs.ticks(it.id).toList() }.filterValues { it.isNotEmpty() },
            states = myDuties.mapNotNull { du -> Prefs.dutyState(du.id)?.let { du.id to it.first } }.toMap(),
            stateAt = myDuties.mapNotNull { du -> Prefs.dutyState(du.id)?.let { du.id to it.second } }.toMap(),
        )
        runCatching {
            val sealed = LiveCrypto.seal(info.key, "$STATUS/$uid", AppJson.encodeToString(MemberStatus.serializer(), status))
            d.collection(OCC).document(occId).collection(STATUS).document(uid)
                .set(mapOf("f" to sealed, "u" to FieldValue.serverTimestamp()))
        }
    }

    private fun readStatuses(occId: String, snap: QuerySnapshot) {
        val info = _links.value[occId] ?: return
        val byPerson = HashMap<String, MemberStatus>()
        for (doc in snap.documents) {
            val sealed = doc.getString("f") ?: continue
            val st = runCatching {
                AppJson.decodeFromString(MemberStatus.serializer(), LiveCrypto.open(info.key, "$STATUS/${doc.id}", sealed))
            }.getOrNull() ?: continue
            if (st.person.isBlank()) continue
            val old = byPerson[st.person]
            byPerson[st.person] = if (old == null) st else old.copy(
                seenAt = maxOf(old.seenAt, st.seenAt),
                ticks = old.ticks + st.ticks,
                states = old.states + st.states,
                stateAt = old.stateAt + st.stateAt,
            )
        }
        _statuses.value = _statuses.value + (occId to byPerson)
    }

    /** For the background check: fetch every live plan once from the server and raise any alerts. */
    suspend fun syncOnce() {
        val d = db ?: return
        if (_links.value.isEmpty()) return
        runCatching { online { signIn() } }.getOrElse { return }
        for (occId in _links.value.keys) {
            val ref = d.collection(OCC).document(occId)
            val meta = runCatching { online { ref.get(Source.SERVER).await() } }.getOrNull() ?: continue
            // Every edit also changes the occasion's own document. When that is as it was, one read is enough.
            val now = System.currentTimeMillis()
            val changedAt = meta.getTimestamp("u")?.toDate()?.time ?: 0L
            val last = Prefs.liveSyncedAt(occId)
            val fullLately = now - Prefs.liveFullAt(occId) in 0 until FULL_EVERY_MS
            if (fullLately && changedAt > 0 && changedAt == last && Repo.get(occId) != null) continue
            var items = if (fullLately && last > 0) changedItems(ref, last) else null
            if (items == null) {
                items = runCatching { online { ref.collection(ITEMS).get(Source.SERVER).await() } }.getOrNull() ?: continue
                Prefs.setLiveFullAt(occId, now)
            }
            val latest = items
            withContext(Dispatchers.Main) {
                metaSnaps[occId] = meta
                itemSnaps[occId] = latest
                rebuild(occId)
                if (!latest.metadata.hasPendingWrites() && !meta.metadata.hasPendingWrites()) _synced.value = _synced.value + occId
            }
            // An edit of the last minutes may still be arriving piece by piece: look again next time.
            Prefs.setLiveSyncedAt(occId, if (now - changedAt > SETTLE_MS) changedAt else changedAt - 1)
        }
        withContext(Dispatchers.Main) { ChangeAlerts.flushAll(appContext) }
    }

    /**
     * Only the items changed since [last] are fetched; the rest are already kept on this phone by Firestore.
     * The server's count of items shows whether any were deleted. Null when the two don't agree (or on any
     * problem): then everything is fetched.
     */
    private suspend fun changedItems(ref: DocumentReference, last: Long): QuerySnapshot? = runCatching {
        val items = ref.collection(ITEMS)
        online { items.whereGreaterThan("u", Timestamp(Date(last - MARGIN_MS))).get(Source.SERVER).await() }
        val count = online { items.count().get(AggregateSource.SERVER).await() }.count
        val kept = online { items.get(Source.CACHE).await() }
        if (kept.size().toLong() == count) kept else null
    }.getOrNull()

    private suspend fun signIn(): String {
        val a = auth ?: throw LiveException(Problem.NOT_SET_UP)
        a.currentUser?.let { return it.uid }
        return a.signInAnonymously().await().user?.uid ?: throw LiveException(Problem.OFFLINE)
    }

    /** Server steps wait for the internet; give up after a while instead of spinning forever. */
    private suspend fun <T> online(block: suspend () -> T): T =
        try {
            withTimeout(25_000) { block() }
        } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
            throw LiveException(Problem.OFFLINE)
        }

    private fun translate(e: Throwable): Throwable = when {
        e is LiveException -> e
        e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED -> LiveException(Problem.REFUSED)
        e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.UNAVAILABLE -> LiveException(Problem.OFFLINE)
        e is com.google.firebase.FirebaseNetworkException -> LiveException(Problem.OFFLINE)
        else -> e
    }

    private val linksSerializer = MapSerializer(String.serializer(), Info.serializer())

    private fun save(occId: String, info: Info?) {
        val map = if (info == null) _links.value - occId else _links.value + (occId to info)
        _links.value = map
        Prefs.liveJson = AppJson.encodeToString(linksSerializer, map)
    }

    // ---------- Sending changes ----------

    /** Sends what changed between [old] and [now]. Called after every edit saved on this phone. */
    fun push(old: Occasion?, now: Occasion) {
        val d = db ?: return
        val info = _links.value[now.id] ?: return
        if (info.role != EDIT) return
        runCatching {
            val ref = d.collection(OCC).document(now.id)
            // Each write is its own request: Firestore queues them while offline and sends them in order.
            val before = old?.let { LiveCodec.items(it) } ?: emptyMap()
            val after = LiveCodec.items(now)
            for ((docId, item) in after) {
                val fields = LiveCodec.changed(info.key, docId, before[docId]?.second, item.second)
                if (fields.isEmpty()) continue
                val doc = ref.collection(ITEMS).document(docId)
                if (docId in before) {
                    // An update never brings back a record someone else has just deleted; the server refuses it instead.
                    doc.update(fields.mapKeys { "f." + it.key } + mapOf("k" to item.first, "u" to FieldValue.serverTimestamp()))
                } else {
                    doc.set(mapOf("k" to item.first, "f" to fields, "u" to FieldValue.serverTimestamp()), SetOptions.merge())
                }
            }
            for (docId in before.keys - after.keys) ref.collection(ITEMS).document(docId).delete()
            // Last, so a phone that sees the occasion's own document change finds the items already there.
            val metaFields = LiveCodec.changed(info.key, "meta", old?.let { LiveCodec.meta(it) }, LiveCodec.meta(now))
            if (metaFields.isNotEmpty()) {
                ref.set(mapOf("m" to metaFields, "u" to FieldValue.serverTimestamp()), SetOptions.merge())
            }
        }
    }

    // ---------- Receiving changes ----------

    private fun listen(occId: String) {
        val d = db ?: return
        if (occId in listeners) return
        val ref = d.collection(OCC).document(occId)
        val regs = mutableListOf(
            ref.addSnapshotListener { snap, err ->
                if (err != null) dropped(occId) else if (snap != null) { metaSnaps[occId] = snap; rebuild(occId) }
            },
            ref.collection(ITEMS).addSnapshotListener { snap, err ->
                if (err != null) dropped(occId) else if (snap != null) { itemSnaps[occId] = snap; rebuild(occId) }
            },
        )
        // Editors also see what each member reported (seen, ticks, status).
        if (_links.value[occId]?.role == EDIT) {
            regs += ref.collection(STATUS).addSnapshotListener { snap, err ->
                if (err == null && snap != null) readStatuses(occId, snap)
            }
        }
        listeners[occId] = regs
    }

    /** A listener stopped (no permission yet, or signed out). Try again next time the app comes back. */
    private fun dropped(occId: String) {
        listeners.remove(occId)?.forEach { it.remove() }
        _synced.value = _synced.value - occId
    }

    private fun rebuild(occId: String) {
        val info = _links.value[occId] ?: return
        val meta = metaSnaps[occId] ?: return
        val items = itemSnaps[occId] ?: return
        if (!meta.exists()) return
        val fromServer = !meta.metadata.isFromCache && !items.metadata.isFromCache &&
            !meta.metadata.hasPendingWrites() && !items.metadata.hasPendingWrites()
        _synced.value = if (fromServer) _synced.value + occId else _synced.value - occId
        val local = Repo.get(occId)
        val docs = items.documents.map { LiveCodec.Doc(it.id, it.getString("k").orEmpty(), it.get("f")) }
        val built = runCatching { LiveCodec.build(occId, info.key, meta.get("m"), docs, local) }.getOrNull() ?: return
        if (built != local) {
            Repo.write(built)
            // The plan just arrived on a phone that joined: let the organiser see this person is in.
            if (local == null) publishStatus(occId)
            // Someone else changed the plan: tell the people whose duties changed.
            if (local != null && ::appContext.isInitialized) runCatching { ChangeAlerts.onChange(appContext, local, built) }
        }
    }
}
