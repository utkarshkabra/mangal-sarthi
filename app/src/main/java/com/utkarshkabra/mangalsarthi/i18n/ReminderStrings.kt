package com.utkarshkabra.mangalsarthi.i18n

/*
 * Text for reminder times: the occasion-wide setting and a duty's own setting.
 * A reminder time is "minutes before the duty"; 0 means that reminder is off.
 */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

/** The choices offered for a duty's own reminders. */
val reminderChoices = listOf(0, 15, 30, 60, 120, 180, 1440)

val Strings.reminderLabel: String
    get() = pick("Reminders", "रिमाइंडर", "रिमाइंडर")

val Strings.reminderOff: String
    get() = pick("Off", "बंद", "बंद")

/** 30 -> "30 मिनट", 120 -> "2 घंटे", 1440 -> "1 दिन". */
fun Strings.minutesText(m: Int): String = when {
    m <= 0 -> reminderOff
    m % 1440 == 0 -> (m / 1440).let { d -> pick(if (d == 1) "1 day" else "$d days", "$d दिन", "$d दिवस") }
    m % 60 == 0 -> (m / 60).let { h -> pick(if (h == 1) "1 hour" else "$h hours", if (h == 1) "1 घंटा" else "$h घंटे", "$h तास") }
    else -> pick("$m min", "$m मिनट", "$m मिनिटे")
}

/** "2 घंटे और 1 घंटा पहले" */
fun Strings.reminderSummary(first: Int, second: Int): String {
    val on = listOf(first, second).filter { it > 0 }.distinct().sortedDescending()
    if (on.isEmpty()) return reminderOff
    val parts = on.map { minutesText(it) }
    return pick(
        parts.joinToString(" and ") + " before",
        parts.joinToString(" और ") + " पहले",
        parts.joinToString(" आणि ") + " आधी",
    )
}

val Strings.reminderFromOccasion: String
    get() = pick("Same as the whole occasion", "पूरे आयोजन की सेटिंग", "संपूर्ण समारंभाची सेटिंग")

val Strings.reminderOwn: String
    get() = pick("Set for this duty only", "सिर्फ इस ड्यूटी के लिए", "फक्त या जबाबदारीसाठी")

val Strings.reminderWhereHelp: String
    get() = pick(
        "To change it for every duty: open the occasion → ⋮ (top right) → Reminder times.",
        "सभी ड्यूटी के लिए बदलना हो तो: आयोजन खोलें → ऊपर दाएं ⋮ → रिमाइंडर का समय।",
        "सर्व जबाबदाऱ्यांसाठी बदलायचे असल्यास: समारंभ उघडा → वर उजवीकडे ⋮ → रिमाइंडरची वेळ.",
    )

val Strings.firstReminderShort: String
    get() = pick("First reminder", "पहला रिमाइंडर", "पहिला रिमाइंडर")

val Strings.secondReminderShort: String
    get() = pick("Second reminder", "दूसरा रिमाइंडर", "दुसरा रिमाइंडर")

val Strings.useOccasionSetting: String
    get() = pick("Use the occasion's setting", "आयोजन की सेटिंग रखें", "समारंभाची सेटिंग ठेवा")
