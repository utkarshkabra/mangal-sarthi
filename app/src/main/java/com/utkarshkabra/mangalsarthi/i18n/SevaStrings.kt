package com.utkarshkabra.mangalsarthi.i18n

/* Text for सेवा पारी: a seva kept going in turns (अखंड रामायण पाठ, bhajan), who sits in which turn. */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

val Strings.sevaPari: String get() = pick("Seva shifts", "सेवा पारी", "सेवा पाळी")
val Strings.sevaAdd: String get() = pick("Add seva shifts", "सेवा पारी जोड़ें", "सेवा पाळी जोडा")
val Strings.sevaNotNeeded: String get() = pick("Not needed", "ज़रूरत नहीं", "गरज नाही")
val Strings.sevaBadgeHelp: String
    get() = pick(
        "For a seva that must go on in turns, like a 24-hour Ramayan path or bhajan: who sits from when to when.",
        "जो सेवा बारी-बारी से चलती है, जैसे 24 घंटे का रामायण पाठ या भजन: कौन कब से कब तक बैठेगा।",
        "जी सेवा पाळीपाळीने चालते, जसे 24 तासांचा रामायण पाठ किंवा भजन: कोण केव्हापासून केव्हापर्यंत बसेल.",
    )
val Strings.sevaNone: String
    get() = pick("No seva shifts yet.", "अभी कोई सेवा पारी नहीं।", "अजून सेवा पाळी नाही.")

// ----- Setting one up -----
val Strings.sevaNew: String get() = pick("New seva shifts", "नई सेवा पारी", "नवी सेवा पाळी")
val Strings.sevaEdit: String get() = pick("Change seva shifts", "सेवा पारी बदलें", "सेवा पाळी बदला")
val Strings.sevaName: String get() = pick("Which seva? (Ramayan path, bhajan…)", "कौन सी सेवा? (रामायण पाठ, भजन…)", "कोणती सेवा? (रामायण पाठ, भजन…)")
val Strings.sevaPlace: String get() = pick("Where (coach, hall…)", "कहाँ (कोच, हॉल…)", "कुठे (कोच, हॉल…)")
val Strings.sevaStarts: String get() = pick("Starts", "कब से", "केव्हापासून")
val Strings.sevaEnds: String get() = pick("Ends", "कब तक", "केव्हापर्यंत")
val Strings.sevaTurnLength: String get() = pick("One turn is", "एक बारी कितनी लंबी", "एक पाळी किती वेळाची")
fun Strings.sevaHours(h: Int): String = pick(if (h == 1) "1 hr" else "$h hr", "$h घंटे", "$h तास")
fun Strings.sevaMinutesLabel(m: Int): String = pick("$m min", "$m मिनट", "$m मिनिटे")
val Strings.sevaNeed: String get() = pick("People in each turn", "हर बारी में कितने लोग", "प्रत्येक पाळीत किती लोक")
fun Strings.sevaWillMake(n: Int): String = pick("$n turns will be made", "$n बारी बनेंगी", "$n पाळ्या तयार होतील")
val Strings.sevaEndBeforeStart: String get() = pick("The end must be after the start.", "ख़त्म होने का समय शुरू होने के बाद होना चाहिए।", "संपण्याची वेळ सुरू होण्यानंतर हवी.")
val Strings.sevaTooMany: String get() = pick("Too many turns: make the turns longer or the time shorter.", "बहुत ज़्यादा बारी: बारी लंबी करें या समय कम करें।", "खूप जास्त पाळ्या: पाळी मोठी करा किंवा वेळ कमी करा.")
val Strings.sevaRemakeNote: String
    get() = pick(
        "Changing the times makes the turns again. People stay in the turn at the same time.",
        "समय बदलने पर बारी फिर से बनेंगी। लोग उसी समय की बारी में रहेंगे।",
        "वेळ बदलल्यास पाळ्या पुन्हा तयार होतील. लोक त्याच वेळेच्या पाळीत राहतील.",
    )
val Strings.sevaDeleteAll: String get() = pick("Delete this seva", "यह सेवा पारी हटाएँ", "ही सेवा पाळी काढा")

// ----- The schedule -----
fun Strings.sevaEvery(turn: String, need: Int): String = pick(
    "Turns of $turn · $need ${if (need == 1) "person" else "people"} each",
    "हर बारी $turn · हर बारी में $need लोग",
    "प्रत्येक पाळी $turn · प्रत्येक पाळीत $need लोक",
)
fun Strings.sevaFilled(full: Int, all: Int): String = pick("$full of $all turns full", "$all में से $full बारी पूरी", "$all पैकी $full पाळ्या पूर्ण")
fun Strings.sevaShort(n: Int): String = pick("$n turns need people", "$n बारी में लोग कम", "$n पाळ्यांत लोक कमी")
fun Strings.sevaClashCount(n: Int): String = pick("$n clashes", "$n टकराव", "$n टक्कर")
val Strings.sevaEmptyTurn: String get() = pick("Nobody yet", "अभी कोई नहीं", "अजून कोणी नाही")
fun Strings.sevaNeedMore(n: Int): String = pick("$n more needed", "$n और चाहिए", "आणखी $n हवे")
val Strings.sevaNow: String get() = pick("Now", "अभी", "आता")
val Strings.sevaNext: String get() = pick("Next", "अगली", "पुढची")
val Strings.sevaOver: String get() = pick("Over", "पूरी हुई", "संपली")
val Strings.sevaAddTurn: String get() = pick("Add a turn", "एक बारी जोड़ें", "एक पाळी जोडा")
val Strings.sevaSpread: String get() = pick("Spread people", "बाँट दें", "वाटून द्या")
val Strings.sevaShare: String get() = pick("Share schedule", "समय-सारणी भेजें", "वेळापत्रक पाठवा")
val Strings.sevaSendEach: String get() = pick("Send each their turns", "हर व्यक्ति को उसकी बारी भेजें", "प्रत्येकाला त्याची पाळी पाठवा")

// ----- One turn -----
val Strings.sevaWhoSits: String get() = pick("Who sits in this turn", "इस बारी में कौन बैठेगा", "या पाळीत कोण बसेल")
fun Strings.sevaPicked(n: Int, need: Int): String = pick("$n of $need chosen", "$need में से $n चुने", "$need पैकी $n निवडले")
fun Strings.sevaBusyWith(what: String, time: String): String = pick("Also at $what ($time)", "$time में $what में भी हैं", "$time ला $what मध्येही आहेत")
val Strings.sevaRemoveThere: String get() = pick("Remove from there", "वहाँ से हटाएँ", "तिथून काढा")
val Strings.sevaClashTitle: String get() = pick("Clashes", "टकराव", "टक्कर")
val Strings.sevaClashHelp: String
    get() = pick(
        "These people are busy elsewhere at this time. Untick them here, or remove them there.",
        "ये लोग इस समय कहीं और भी हैं। यहाँ से टिक हटाएँ या वहाँ से हटा दें।",
        "हे लोक या वेळी दुसरीकडेही आहेत. इथली खूण काढा किंवा तिथून काढा.",
    )
val Strings.sevaTurnTime: String get() = pick("Turn time", "बारी का समय", "पाळीची वेळ")
val Strings.sevaDeleteTurn: String get() = pick("Delete this turn", "यह बारी हटाएँ", "ही पाळी काढा")
val Strings.sevaKaryakartas: String get() = pick("Karyakartas", "कार्यकर्ता", "कार्यकर्ते")
val Strings.sevaYatris: String get() = pick("Yatris", "यात्री", "यात्री")

// ----- Spreading people -----
val Strings.sevaSpreadHelp: String
    get() = pick(
        "Choose who can sit. Empty places are shared out evenly in time order, with rest between turns and no clashes.",
        "चुनें कौन-कौन बैठ सकते हैं। खाली जगह समय के क्रम से सबमें बराबर बँटेंगी, बारी के बीच आराम रहेगा और टकराव नहीं होगा।",
        "कोण बसू शकतात ते निवडा. रिकाम्या जागा वेळेच्या क्रमाने सर्वांत समान वाटल्या जातील, पाळ्यांमध्ये विश्रांती आणि टक्कर नाही.",
    )
val Strings.sevaSelectAll: String get() = pick("Select all", "सबको चुनें", "सर्व निवडा")
val Strings.sevaSelectNone: String get() = pick("Clear", "सब हटाएँ", "सर्व काढा")
fun Strings.sevaSpreadWill(places: Int, turns: Int): String = pick("$places places in $turns turns will be filled", "$turns बारी में $places जगह भरेंगी", "$turns पाळ्यांत $places जागा भरतील")
val Strings.sevaSpreadNothing: String get() = pick("Nothing to fill with these people.", "इन लोगों से भरने को कुछ नहीं।", "या लोकांनी भरण्यासारखे काही नाही.")
val Strings.sevaSpreadGo: String get() = pick("Fill now", "अभी भरें", "आता भरा")
fun Strings.sevaPeopleChosen(n: Int): String = pick("$n chosen", "$n चुने", "$n निवडले")

// ----- Yatri page, आज, messages -----
val Strings.sevaMine: String get() = pick("Seva shifts", "सेवा पारी", "सेवा पाळी")
val Strings.sevaNoTurns: String get() = pick("No turns", "कोई बारी नहीं", "पाळी नाही")
fun Strings.sevaScheduleTitle(name: String): String = pick("🙏 *$name* · seva shifts", "🙏 *$name* · सेवा पारी", "🙏 *$name* · सेवा पाळी")
fun Strings.sevaPersonalMessage(name: String, occ: String, lines: String): String = pick(
    "🙏 Namaste $name,\nYour seva shifts in *$occ*:\n$lines\n\nPlease come 10 minutes early. 🙏",
    "🙏 नमस्ते $name,\n*$occ* में आपकी सेवा पारी:\n$lines\n\nकृपया 10 मिनट पहले पहुँचें। 🙏",
    "🙏 नमस्कार $name,\n*$occ* मधील तुमची सेवा पाळी:\n$lines\n\nकृपया 10 मिनिटे आधी या. 🙏",
)
val Strings.sevaNoPhoneShort: String get() = pick("no mobile", "मोबाइल नहीं", "मोबाईल नाही")

// ----- PDF -----
val Strings.pdfSeva: String get() = pick("Seva shifts", "सेवा पारी", "सेवा पाळी")
val Strings.pdfSevaHelp: String get() = pick("Each seva turn by turn, with names and blank lines to fill", "हर सेवा बारी-बारी से, नाम और खाली जगह के साथ", "प्रत्येक सेवा पाळीनुसार, नावे आणि रिकाम्या जागांसह")
val Strings.pdfSevaPeople: String get() = pick("Seva shifts by person", "हर व्यक्ति की सेवा पारी", "प्रत्येकाची सेवा पाळी")
val Strings.pdfSevaPeopleHelp: String get() = pick("Everyone with all their turns", "हर व्यक्ति और उसकी सारी बारी", "प्रत्येक व्यक्ती आणि तिच्या सर्व पाळ्या")
val Strings.colTurn: String get() = pick("Turn", "बारी", "पाळी")
val Strings.colSevaPeople: String get() = pick("Who sits", "कौन बैठेगा", "कोण बसेल")
val Strings.colSeva: String get() = pick("Seva", "सेवा", "सेवा")
