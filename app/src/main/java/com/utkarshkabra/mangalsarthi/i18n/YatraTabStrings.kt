package com.utkarshkabra.mangalsarthi.i18n

/* Text for a yatra's own tabs: आज · सफ़र · ठहरना · यात्री · काम. */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

val Strings.yatraTeam: String get() = pick("Team", "टीम", "टीम")
val Strings.yatraContacts: String get() = pick("Contacts", "संपर्क", "संपर्क")
val Strings.searchYatris: String get() = pick("Search yatri (name, number, town)", "यात्री खोजें (नाम, नंबर, शहर)", "यात्री शोधा (नाव, नंबर, गाव)")
fun Strings.allYatrisChip(n: Int): String = pick("All $n", "सब $n", "सर्व $n")
fun Strings.noRoomChip(n: Int): String = pick("No room $n", "बिना कमरे $n", "खोलीशिवाय $n")
val Strings.noRoomYet: String get() = pick("No room yet", "अभी कमरा नहीं", "अजून खोली नाही")
val Strings.roomsAndChanges: String get() = pick("Give rooms, move, edit", "कमरे दें, बदलें, सुधारें", "खोल्या द्या, बदला, दुरुस्त करा")
val Strings.addYatri: String get() = pick("Add yatri", "यात्री जोड़ें", "यात्री जोडा")
val Strings.noYatrisYet: String
    get() = pick(
        "No yatris yet. Add them one by one, or all at once from a plan file or a list.",
        "अभी कोई यात्री नहीं। एक-एक करके जोड़ें, या योजना फ़ाइल / सूची से सब एक साथ।",
        "अजून यात्री नाहीत. एक-एक जोडा, किंवा योजना फाइल / यादीतून सर्व एकदम.",
    )
val Strings.yatraStartsIn: String get() = pick("Yatra starts", "यात्रा शुरू", "यात्रा सुरू")
