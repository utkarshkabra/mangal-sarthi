package com.utkarshkabra.mangalsarthi.data

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.SetOptions
import com.utkarshkabra.mangalsarthi.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer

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
    const val EDIT = "e"
    const val VIEW = "v"

    private val _links = MutableStateFlow<Map<String, Info>>(emptyMap())
    /** Occasions this phone follows live, with their keys and role. */
    val links: StateFlow<Map<String, Info>> = _links.asStateFlow()

    private val _synced = MutableStateFlow<Set<String>>(emptySet())
    /** Live occasions whose latest copy came from the server, with nothing waiting to be sent. */
    val synced: StateFlow<Set<String>> = _synced.asStateFlow()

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
        if (occId in _links.value) save(occId, null)
    }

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
            val metaFields = LiveCodec.changed(info.key, "meta", old?.let { LiveCodec.meta(it) }, LiveCodec.meta(now))
            if (metaFields.isNotEmpty()) {
                ref.set(mapOf("m" to metaFields, "u" to FieldValue.serverTimestamp()), SetOptions.merge())
            }
            val before = old?.let { LiveCodec.items(it) } ?: emptyMap()
            val after = LiveCodec.items(now)
            for ((docId, item) in after) {
                val fields = LiveCodec.changed(info.key, docId, before[docId]?.second, item.second)
                if (fields.isEmpty()) continue
                ref.collection(ITEMS).document(docId)
                    .set(mapOf("k" to item.first, "f" to fields, "u" to FieldValue.serverTimestamp()), SetOptions.merge())
            }
            for (docId in before.keys - after.keys) ref.collection(ITEMS).document(docId).delete()
        }
    }

    // ---------- Receiving changes ----------

    private fun listen(occId: String) {
        val d = db ?: return
        if (occId in listeners) return
        val ref = d.collection(OCC).document(occId)
        listeners[occId] = listOf(
            ref.addSnapshotListener { snap, err ->
                if (err != null) dropped(occId) else if (snap != null) { metaSnaps[occId] = snap; rebuild(occId) }
            },
            ref.collection(ITEMS).addSnapshotListener { snap, err ->
                if (err != null) dropped(occId) else if (snap != null) { itemSnaps[occId] = snap; rebuild(occId) }
            },
        )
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
        if (built != local) Repo.write(built)
    }
}
