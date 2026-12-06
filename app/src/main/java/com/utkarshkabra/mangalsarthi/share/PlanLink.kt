package com.utkarshkabra.mangalsarthi.share

import com.utkarshkabra.mangalsarthi.data.AppJson
import com.utkarshkabra.mangalsarthi.data.Live
import com.utkarshkabra.mangalsarthi.data.Occasion
import com.utkarshkabra.mangalsarthi.data.PlanOps
import com.utkarshkabra.mangalsarthi.data.Prefs
import com.utkarshkabra.mangalsarthi.data.Repo
import java.io.ByteArrayOutputStream
import java.util.Base64
import java.util.zip.Deflater
import java.util.zip.Inflater

/**
 * The whole plan travels inside the link, after the "#". Browsers never send that part to any server,
 * so the plan only ever lives on the phones of people in the WhatsApp group.
 */
object PlanLink {
    const val PAGE = "https://utkarshkabra.github.io/mangal-sarthi/p/"
    const val APK = "https://github.com/utkarshkabra/mangal-sarthi/releases/latest/download/mangal-sarthi.apk"
    const val HOME_PAGE = "https://utkarshkabra.github.io/mangal-sarthi/"
    private const val FORMAT = "1"

    fun encode(o: Occasion): String {
        val json = AppJson.encodeToString(Occasion.serializer(), o).toByteArray(Charsets.UTF_8)
        val deflater = Deflater(Deflater.BEST_COMPRESSION, true)
        deflater.setInput(json)
        deflater.finish()
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        while (!deflater.finished()) {
            val n = deflater.deflate(buf)
            out.write(buf, 0, n)
        }
        deflater.end()
        return FORMAT + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(out.toByteArray())
    }

    fun link(o: Occasion): String = PAGE + "#" + encode(o)

    /** Marker for plans sent as plain text: "MS-PLAN:1.xxxx". */
    const val MARKER = "MS-PLAN:"

    /** WhatsApp reliably makes links clickable only up to about this length. */
    private const val MAX_LINK = 1800

    /**
     * What to put in a WhatsApp message so the plan arrives whole: a tappable link for small plans,
     * or copy instructions plus the plan as plain text for big ones.
     */
    fun forMessage(o: Occasion, copyHelp: String): String {
        val data = encode(o)
        val url = PAGE + "#" + data
        return if (url.length <= MAX_LINK) url else "$copyHelp\n\n$MARKER$data"
    }

    /** True if the text seems to carry a plan, even a broken one. */
    fun looksLikePlan(text: String?): Boolean =
        text != null && (text.contains("mangal-sarthi/p/") || text.contains("mangalsarthi://import") || text.contains(MARKER))

    fun decode(data: String): Occasion? = runCatching {
        val payload = data.substringAfter('.', data)
        val bytes = Base64.getUrlDecoder().decode(payload)
        val inflater = Inflater(true)
        inflater.setInput(bytes)
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        var guard = 0
        while (!inflater.finished() && guard++ < 10_000) {
            val n = inflater.inflate(buf)
            if (n == 0 && (inflater.needsInput() || inflater.needsDictionary())) break
            out.write(buf, 0, n)
        }
        inflater.end()
        AppJson.decodeFromString(Occasion.serializer(), out.toString(Charsets.UTF_8.name()))
    }.getOrNull()

    private val patterns = listOf(
        Regex("""mangal-sarthi/p/?#([A-Za-z0-9_\-.]+)"""),
        Regex("""mangalsarthi://import\?d=([A-Za-z0-9_\-.]+)"""),
        Regex("""MS-PLAN:\s*([A-Za-z0-9_\-.]+)"""),
    )

    /** Finds a plan inside any text: a full WhatsApp message, the link alone, or the app link. */
    fun findIn(raw: String?): Occasion? {
        if (raw.isNullOrBlank()) return null
        // Some apps slip invisible characters into long text; they are never part of a plan.
        val text = raw.replace(Regex("[\\u00AD\\u200B-\\u200F\\u2060\\uFEFF]"), "")
        for (p in patterns) {
            val m = p.find(text) ?: continue
            decode(m.groupValues[1])?.let { return it }
        }
        return null
    }

    enum class ImportResult { NEW, UPDATED, SAME_OR_OLDER }

    /** Saves an incoming plan, merging it with this phone's copy if there is one. */
    fun save(incoming: Occasion): ImportResult {
        val local = Repo.get(incoming.id)
        return if (local == null) {
            // A ready-made plan with no organiser yet: whoever opens it first becomes the organiser.
            val plan = if (incoming.organizerPhone.isBlank()) {
                val me = Prefs.profile.value
                PlanOps.withOrganizer(incoming, me.name, me.phone, System.currentTimeMillis())
            } else incoming
            Repo.write(plan)
            ImportResult.NEW
        } else {
            val merged = PlanOps.merge(local, incoming)
            if (merged == local) ImportResult.SAME_OR_OLDER else {
                Repo.write(merged)
                Live.push(local, merged)   // a plan file opened on a live plan's editor phone goes out to everyone
                ImportResult.UPDATED
            }
        }
    }
}
