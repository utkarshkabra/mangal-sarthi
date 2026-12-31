package com.utkarshkabra.mangalsarthi.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/*
 * How a live plan is stored: each event, duty, person and vendor is one item, and each of its fields
 * is locked separately with the occasion's key. Kept apart from Firebase so it can be tested on its own.
 */

internal object LiveCodec {
    /** One stored item: its document id, kind ("e", "d", "p", "v") and its locked fields as stored. */
    class Doc(val id: String, val kind: String, val fields: Any?)

    /** The occasion's own fields (name, families, reminder times...), without its lists. */
    fun meta(o: Occasion): JsonObject {
        val obj = AppJson.encodeToJsonElement(
            Occasion.serializer(),
            o.copy(events = emptyList(), people = emptyList(), vendors = emptyList(), deleted = emptyList(), stays = emptyList(), guests = emptyList(), groups = emptyList()),
        ).jsonObject
        return JsonObject(obj - "i")
    }

    /** Every event, duty, person and vendor as its own item: document id to (kind, fields). */
    fun items(o: Occasion): Map<String, Pair<String, JsonObject>> {
        val out = LinkedHashMap<String, Pair<String, JsonObject>>()
        for (e in o.events) {
            out["e_${e.id}"] = "e" to AppJson.encodeToJsonElement(Event.serializer(), e.copy(duties = emptyList())).jsonObject
            for (d in e.duties) {
                val obj = AppJson.encodeToJsonElement(Duty.serializer(), d).jsonObject
                out["d_${d.id}"] = "d" to JsonObject(obj + ("ev" to JsonPrimitive(e.id)))
            }
        }
        for (p in o.people) out["p_${p.id}"] = "p" to AppJson.encodeToJsonElement(Person.serializer(), p).jsonObject
        for (v in o.vendors) out["v_${v.id}"] = "v" to AppJson.encodeToJsonElement(Vendor.serializer(), v).jsonObject
        // Places, rooms and guests. Older app versions skip these kinds, so they never touch them.
        for (st in o.stays) {
            out["s_${st.id}"] = "s" to AppJson.encodeToJsonElement(Stay.serializer(), st.copy(rooms = emptyList())).jsonObject
            for (r in st.rooms) {
                val obj = AppJson.encodeToJsonElement(Room.serializer(), r).jsonObject
                out["r_${r.id}"] = "r" to JsonObject(obj + ("sv" to JsonPrimitive(st.id)))
            }
        }
        for (g in o.guests) out["g_${g.id}"] = "g" to AppJson.encodeToJsonElement(Guest.serializer(), g).jsonObject
        // Groups of yatris: also a kind of their own, which older app versions leave alone.
        for (t in o.groups) out["t_${t.id}"] = "t" to AppJson.encodeToJsonElement(YatriGroup.serializer(), t).jsonObject
        return out
    }

    /** The fields that differ, locked. A field that disappeared is sent as a locked "null". */
    fun changed(key: String, docId: String, before: JsonObject?, now: JsonObject): Map<String, String> {
        val out = HashMap<String, String>()
        for ((k, v) in now) if (before?.get(k) != v) out[k] = LiveCrypto.seal(key, "$docId/$k", v.toString())
        before?.keys?.filter { it !in now }?.forEach { out[it] = LiveCrypto.seal(key, "$docId/$it", "null") }
        return out
    }

    private val cache = HashMap<String, Pair<Any?, JsonObject>>()

    /** Unlocks one document's fields. Fields that cannot be unlocked are skipped. */
    fun open(key: String, docId: String, raw: Any?): JsonObject {
        val cacheKey = "$key/$docId"
        cache[cacheKey]?.let { (seen, obj) -> if (seen == raw) return obj }
        val m = LinkedHashMap<String, JsonElement>()
        (raw as? Map<*, *>)?.forEach { (k, v) ->
            if (k is String && v is String) {
                val el = runCatching { Json.parseToJsonElement(LiveCrypto.open(key, "$docId/$k", v)) }.getOrNull()
                if (el != null && el !is JsonNull) m[k] = el
            }
        }
        val obj = JsonObject(m)
        cache[cacheKey] = raw to obj
        return obj
    }

    /**
     * The plan from its stored items. One item that cannot be read (half of a record left behind when someone
     * edited it just as another person deleted it) is left out, so it never stops the whole plan from updating.
     */
    fun build(occId: String, key: String, metaFields: Any?, items: List<Doc>, local: Occasion?): Occasion? =
        runCatching { assemble(occId, key, metaFields, items, local) }
            .getOrElse { assemble(occId, key, metaFields, items.filter { readable(key, it) }, local) }

    /** Whether this item on its own is a whole record. */
    private fun readable(key: String, doc: Doc): Boolean = runCatching {
        val obj = JsonObject(open(key, doc.id, doc.fields) + ("i" to JsonPrimitive(doc.id.substringAfter('_'))))
        when (doc.kind) {
            "e" -> AppJson.decodeFromJsonElement(Event.serializer(), obj)
            "d" -> AppJson.decodeFromJsonElement(Duty.serializer(), JsonObject(obj - "ev"))
            "p" -> AppJson.decodeFromJsonElement(Person.serializer(), obj)
            "v" -> AppJson.decodeFromJsonElement(Vendor.serializer(), obj)
            "s" -> AppJson.decodeFromJsonElement(Stay.serializer(), obj)
            "r" -> AppJson.decodeFromJsonElement(Room.serializer(), JsonObject(obj - "sv"))
            "g" -> AppJson.decodeFromJsonElement(Guest.serializer(), obj)
            "t" -> AppJson.decodeFromJsonElement(YatriGroup.serializer(), obj)
        }
    }.isSuccess

    private fun assemble(occId: String, key: String, metaFields: Any?, items: List<Doc>, local: Occasion?): Occasion? {
        val metaObj = open(key, "meta", metaFields)
        if (metaObj["n"] == null) return null   // the owner has not finished putting it up yet
        val events = ArrayList<Pair<String, JsonObject>>()
        val duties = ArrayList<Triple<String, String, JsonObject>>()
        val people = ArrayList<Pair<String, JsonObject>>()
        val vendors = ArrayList<Pair<String, JsonObject>>()
        val stays = ArrayList<Pair<String, JsonObject>>()
        val rooms = ArrayList<Triple<String, String, JsonObject>>()
        val guests = ArrayList<Pair<String, JsonObject>>()
        val groups = ArrayList<Pair<String, JsonObject>>()
        for (doc in items) {
            val id = doc.id.substringAfter('_')
            val obj = JsonObject(open(key, doc.id, doc.fields) + ("i" to JsonPrimitive(id)))
            when (doc.kind) {
                "e" -> events += id to obj
                "d" -> {
                    val ev = (obj["ev"] as? JsonPrimitive)?.contentOrNull ?: continue
                    duties += Triple(id, ev, JsonObject(obj - "ev"))
                }
                "p" -> people += id to obj
                "v" -> vendors += id to obj
                "s" -> stays += id to obj
                "r" -> {
                    val sv = (obj["sv"] as? JsonPrimitive)?.contentOrNull ?: continue
                    rooms += Triple(id, sv, JsonObject(obj - "sv"))
                }
                "g" -> guests += id to obj
                "t" -> groups += id to obj
            }
        }
        // Keep the order this phone already shows; new items go at the end.
        fun <T> ordered(list: List<Pair<String, T>>, localIds: List<String>): List<Pair<String, T>> {
            val index = localIds.withIndex().associate { it.value to it.index }
            return list.sortedWith(compareBy({ index[it.first] ?: Int.MAX_VALUE }, { it.first }))
        }
        val localEvents = local?.events.orEmpty()
        val eventArray = JsonArray(ordered(events, localEvents.map { it.id }).map { (eid, obj) ->
            val localDuties = localEvents.firstOrNull { it.id == eid }?.duties.orEmpty().map { it.id }
            val ds = ordered(duties.filter { it.second == eid }.map { it.first to it.third }, localDuties).map { it.second }
            JsonObject(obj + ("k" to JsonArray(ds)))
        })
        val localStays = local?.stays.orEmpty()
        val stayArray = JsonArray(ordered(stays, localStays.map { it.id }).map { (sid, obj) ->
            val localRooms = localStays.firstOrNull { it.id == sid }?.rooms.orEmpty().map { it.id }
            val rs = ordered(rooms.filter { it.second == sid }.map { it.first to it.third }, localRooms).map { it.second }
            JsonObject(obj + ("rm" to JsonArray(rs)))
        })
        val whole = JsonObject(
            metaObj + mapOf(
                "sy" to stayArray,
                "gs" to JsonArray(ordered(guests, local?.guests.orEmpty().map { it.id }).map { it.second }),
                "gr" to JsonArray(ordered(groups, local?.groups.orEmpty().map { it.id }).map { it.second }),
                "i" to JsonPrimitive(occId),
                "e" to eventArray,
                "p" to JsonArray(ordered(people, local?.people.orEmpty().map { it.id }).map { it.second }),
                "vd" to JsonArray(ordered(vendors, local?.vendors.orEmpty().map { it.id }).map { it.second }),
                "x" to JsonArray(local?.deleted.orEmpty().map { JsonPrimitive(it) }),
            ),
        )
        return AppJson.decodeFromJsonElement(Occasion.serializer(), whole)
    }
}

/** AES-256-GCM. Each value gets a fresh random nonce and is tied to its item and field name. */
object LiveCrypto {
    private val random = SecureRandom()
    private val encoder = Base64.getUrlEncoder().withoutPadding()
    private val decoder = Base64.getUrlDecoder()

    fun random(bytes: Int): String = encoder.encodeToString(ByteArray(bytes).also { random.nextBytes(it) })

    fun seal(key: String, label: String, plain: String): String {
        val nonce = ByteArray(12).also { random.nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(decoder.decode(key), "AES"), GCMParameterSpec(128, nonce))
        cipher.updateAAD(label.toByteArray(Charsets.UTF_8))
        return encoder.encodeToString(nonce + cipher.doFinal(plain.toByteArray(Charsets.UTF_8)))
    }

    fun open(key: String, label: String, sealed: String): String {
        val bytes = decoder.decode(sealed)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(decoder.decode(key), "AES"), GCMParameterSpec(128, bytes, 0, 12))
        cipher.updateAAD(label.toByteArray(Charsets.UTF_8))
        return String(cipher.doFinal(bytes, 12, bytes.size - 12), Charsets.UTF_8)
    }
}
