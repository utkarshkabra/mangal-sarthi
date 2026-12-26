package com.utkarshkabra.mangalsarthi.i18n

/* Text for choosing people by group, giving a whole group a duty or a सेवा पारी turn, and copying a turn's people. */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

val Strings.teamEveryone: String get() = pick("Everyone", "सब लोग", "सर्वजण")
fun Strings.teamChosen(n: Int): String = pick("Chosen ($n)", "चुने हुए ($n)", "निवडलेले ($n)")
val Strings.teamChosenHelp: String get() = pick("Tap a name to remove", "हटाने के लिए नाम पर टैप करें", "काढण्यासाठी नावावर टॅप करा")
val Strings.teamShowAll: String get() = pick("Show all", "सब दिखाएँ", "सर्व दाखवा")
val Strings.teamClear: String get() = pick("Remove all", "सबको हटाएँ", "सर्वांना काढा")
fun Strings.teamAddGroup(n: Int): String = pick("Add whole group ($n)", "पूरा समूह जोड़ें ($n)", "संपूर्ण गट जोडा ($n)")
fun Strings.teamRemoveGroup(n: Int): String = pick("Remove whole group ($n)", "पूरा समूह हटाएँ ($n)", "संपूर्ण गट काढा ($n)")
fun Strings.teamSameNumber(name: String): String = pick("Same mobile: $name", "इसी नंबर पर: $name", "याच नंबरवर: $name")

val Strings.pickYatris: String get() = pick("Select yatris", "यात्री चुनें", "यात्री निवडा")
fun Strings.pickedYatris(n: Int): String = pick("$n selected", "$n यात्री चुने", "$n यात्री निवडले")
fun Strings.pickAllShown(n: Int): String = pick("All shown ($n)", "दिख रहे सब ($n)", "दिसणारे सर्व ($n)")
val Strings.putInGroup: String get() = pick("Put in group", "समूह में डालें", "गटात टाका")
val Strings.giveDuty: String get() = pick("Give duty", "ड्यूटी दें", "ड्युटी द्या")
val Strings.giveGroupDuty: String get() = pick("Duty for whole group", "पूरे समूह को ड्यूटी दें", "संपूर्ण गटाला ड्युटी द्या")
val Strings.groupNew: String get() = pick("New group name", "नए समूह का नाम", "नव्या गटाचे नाव")
val Strings.groupNone: String get() = pick("Take out of group", "समूह से हटाएँ", "गटातून काढा")
val Strings.groupOneOnly: String
    get() = pick("A yatri is in one group at a time; the old group is replaced.", "एक यात्री एक ही समूह में रहता है; पुराना समूह बदल जाएगा।", "एक यात्री एकाच गटात असतो; जुना गट बदलेल.")

val Strings.toOtherTurn: String get() = pick("Everyone to another turn", "सबको दूसरी बारी में", "सर्वांना दुसऱ्या पाळीत")
fun Strings.givePeopleDuty(n: Int): String = pick("Duty for $n people", "$n लोगों को ड्यूटी दें", "$n जणांना ड्युटी द्या")
val Strings.givePeopleHelp: String
    get() = pick("They are added to whoever is already there. You can remove anyone later.", "ये लोग वहाँ पहले से मौजूद लोगों के साथ जुड़ेंगे। बाद में किसी को भी हटा सकते हैं।", "हे लोक तिथे आधीच असलेल्यांसोबत जोडले जातील. नंतर कोणालाही काढू शकता.")
val Strings.keepHereToo: String get() = pick("Keep here too", "यहाँ भी रहें", "इथेही राहू द्या")
val Strings.moveFromHere: String get() = pick("Move from here", "यहाँ से हटाकर", "इथून हलवा")
fun Strings.peopleThere(n: Int): String = pick(if (n == 0) "nobody yet" else "$n there", if (n == 0) "अभी कोई नहीं" else "$n लोग हैं", if (n == 0) "अजून कोणी नाही" else "$n जण आहेत")
fun Strings.busyThen(n: Int, names: String): String = pick("$n busy then: $names", "$n का टकराव: $names", "$n जणांची टक्कर: $names")
val Strings.dutiesHeading: String get() = pick("Other duties", "बाकी ड्यूटी", "इतर ड्युटी")
