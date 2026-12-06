package com.utkarshkabra.mangalsarthi.share

import com.utkarshkabra.mangalsarthi.data.Live

/**
 * Invite links for a live plan. Everything after the "#" stays on the phone: browsers never send it,
 * so the lock key and secrets never reach the web page's server.
 *
 *   editor link: .../j/#<occasion>.e.<edit secret>.<view secret>.<key>
 *   view link:   .../j/#<occasion>.v.<view secret>.<key>
 */
object LiveLink {
    const val PAGE = "https://utkarshkabra.github.io/mangal-sarthi/j/"

    class Parsed(val occId: String, val role: String, val edit: String, val view: String, val key: String)

    fun editLink(occId: String, info: Live.Info): String? =
        if (info.edit.isBlank()) null else PAGE + "#" + listOf(occId, Live.EDIT, info.edit, info.view, info.key).joinToString(".")

    fun viewLink(occId: String, info: Live.Info): String? =
        if (info.view.isBlank()) null else PAGE + "#" + listOf(occId, Live.VIEW, info.view, info.key).joinToString(".")

    private val pattern = Regex("""(?:mangal-sarthi/j/?#|mangalsarthi://join\?d=)([A-Za-z0-9_\-.]+)""")

    /** Finds an invite link inside any text: a whole WhatsApp message, the link alone, or the app link. */
    fun find(raw: String?): Parsed? {
        if (raw.isNullOrBlank()) return null
        val text = raw.replace(Regex("[\\u00AD\\u200B-\\u200F\\u2060\\uFEFF]"), "")
        val data = pattern.find(text)?.groupValues?.get(1) ?: return null
        val p = data.split('.')
        return when {
            p.size == 5 && p[1] == Live.EDIT -> Parsed(p[0], Live.EDIT, p[2], p[3], p[4])
            p.size == 4 && p[1] == Live.VIEW -> Parsed(p[0], Live.VIEW, "", p[2], p[3])
            else -> null
        }
    }

    fun looksLikeLink(text: String?): Boolean =
        text != null && (text.contains("mangal-sarthi/j/") || text.contains("mangalsarthi://join"))
}
