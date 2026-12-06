package com.utkarshkabra.mangalsarthi.i18n

import com.utkarshkabra.mangalsarthi.ui.theme.Skin

/* Text for the app's colour skins and the new card layouts. */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

val Strings.appColour: String
    get() = pick("App colour", "ऐप का रंग", "ॲपचा रंग")

val Strings.appColourHelp: String
    get() = pick(
        "You can change this any time in Settings.",
        "इसे कभी भी सेटिंग्स में बदल सकते हैं।",
        "हे कधीही सेटिंग्जमध्ये बदलू शकता.",
    )

fun Strings.skinName(k: Skin): String = when (k) {
    Skin.KUMKUM -> pick("Kumkum", "कुमकुम", "कुंकू")
    Skin.GENDA -> pick("Marigold", "गेंदा", "झेंडू")
    Skin.MOR -> pick("Peacock", "मोरपंखी", "मोरपंखी")
}

val Strings.noOneYet: String
    get() = pick("No one yet", "अभी कोई नहीं", "अजून कोणी नाही")

val Strings.allSet: String
    get() = pick("All set", "सब तय", "सर्व ठरले")

val Strings.whatsApp: String
    get() = "WhatsApp"

// ---- आज (Today) screen ----

val Strings.tabToday: String
    get() = pick("Today", "आज", "आज")

val Strings.daysToGo: String
    get() = pick("days to go", "दिन बाकी", "दिवस बाकी")

val Strings.dayToGo: String
    get() = pick("day to go", "दिन बाकी", "दिवस बाकी")

val Strings.itsToday: String
    get() = pick("It's today!", "आज है!", "आज आहे!")

val Strings.completed: String
    get() = pick("Completed", "संपन्न", "संपन्न")

val Strings.dutiesHavePeople: String
    get() = pick("duties have people", "ड्यूटी में लोग तय", "जबाबदाऱ्यांना लोक ठरले")

val Strings.yourNextDuty: String
    get() = pick("Your next duty", "आपकी अगली ड्यूटी", "तुमची पुढची जबाबदारी")

val Strings.noNextDuty: String
    get() = pick("No upcoming duty for you", "आपकी कोई आने वाली ड्यूटी नहीं", "तुमची पुढची जबाबदारी नाही")

val Strings.needsAttention: String
    get() = pick("Needs attention", "ध्यान दें", "लक्ष द्या")

fun Strings.dutiesNoOne(n: Int): String =
    pick(if (n == 1) "1 duty has no one yet" else "$n duties have no one yet", "$n ड्यूटी में अभी कोई नहीं", "$n जबाबदाऱ्यांना अजून कोणी नाही")

fun Strings.peopleNoNumber(n: Int): String =
    pick(if (n == 1) "1 person has no number" else "$n people have no number", "$n लोगों के नंबर नहीं", "$n लोकांचे नंबर नाहीत")

val Strings.addAction: String
    get() = pick("Add", "जोड़ें", "जोडा")

val Strings.fillAction: String
    get() = pick("Fill", "भरें", "भरा")

val Strings.everyDutyHasPeople: String
    get() = pick("Every duty has people", "हर ड्यूटी में लोग तय हैं", "प्रत्येक जबाबदारीला लोक ठरले")

val Strings.todaysEvents: String
    get() = pick("Today's events", "आज का कार्यक्रम", "आजचे कार्यक्रम")

fun Strings.nextEventsOn(day: String): String =
    pick("Next · $day", "अगला · $day", "पुढचे · $day")

val Strings.open2: String
    get() = pick("Open", "देखें", "पहा")

// ---- filters ----

val Strings.filterAll: String
    get() = pick("All", "सब", "सर्व")

val Strings.filterMine: String
    get() = pick("Mine", "मेरी", "माझ्या")

val Strings.filterNoOne: String
    get() = pick("No one yet", "बिना लोग", "कोणी नाही")

val Strings.filterCollab: String
    get() = pick("Collaborators", "सहयोगी", "सहकारी")

val Strings.filterNoNumber: String
    get() = pick("No number", "बिना नंबर", "नंबर नाही")

val Strings.filterNoDuty: String
    get() = pick("No duty", "बिना ड्यूटी", "जबाबदारी नाही")

val Strings.filterNeedsNumber: String
    get() = pick("Needs number", "नंबर चाहिए", "नंबर हवा")

fun Strings.mineCount(n: Int): String =
    pick("$n mine", "मेरी $n", "माझ्या $n")

val Strings.throughoutShort: String
    get() = pick("All days", "पूरे आयोजन में", "संपूर्ण समारंभात")

val Strings.daily: String
    get() = pick("daily", "रोज़", "रोज")

// ---- duty page ----

val Strings.samagri: String
    get() = pick("Samagri", "सामग्री", "साहित्य")

fun Strings.readyCount(done: Int, total: Int): String =
    pick("$done/$total ready", "$done/$total तैयार", "$done/$total तयार")

val Strings.tapWhenReady: String
    get() = pick("Tap an item when it is ready", "जो सामान तैयार हो, उस पर टैप करें", "जे साहित्य तयार आहे त्यावर टॅप करा")

val Strings.whoWillDoIt: String
    get() = pick("Who will do it", "कौन करेगा", "कोण करणार")

val Strings.remindAllOnWa: String
    get() = pick("Remind everyone on WhatsApp", "सबको WhatsApp पर याद दिलाएँ", "सर्वांना WhatsApp वर आठवण करा")

val Strings.sendToPerson: String
    get() = pick("Send this duty on WhatsApp", "यह ड्यूटी WhatsApp पर भेजें", "ही जबाबदारी WhatsApp वर पाठवा")
