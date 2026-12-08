package com.utkarshkabra.mangalsarthi.i18n

/* Text for saving a checked list, and for clearing guests that were added twice. */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

// ----- Saving a list, and entries added twice -----

val Strings.addingList: String get() = pick("Adding guests and rooms…", "मेहमान और कमरे जोड़े जा रहे हैं…", "पाहुणे आणि खोल्या जोडत आहे…")
fun Strings.twiceCard(n: Int): String = pick(
    "$n guests look added twice — check",
    "$n मेहमान दो बार जुड़े लगते हैं — देखें",
    "$n पाहुणे दोनदा जोडलेले दिसतात — पाहा",
)
val Strings.twiceTitle: String get() = pick("Added twice", "दो बार जुड़े मेहमान", "दोनदा जोडलेले पाहुणे")
val Strings.twiceHelp: String
    get() = pick(
        "Same name, same mobile and same room. Choose how many of each to keep; the rest are removed.",
        "एक ही नाम, एक ही मोबाइल और एक ही कमरा। हर नाम के कितने रखने हैं चुनें, बाकी हटा दिए जाएँगे।",
        "एकच नाव, एकच मोबाइल आणि एकच खोली. प्रत्येकी किती ठेवायचे ते निवडा, बाकीचे काढले जातील.",
    )
fun Strings.twiceTimes(n: Int): String = pick("$n times", "$n बार", "$n वेळा")
val Strings.keepLabel: String get() = pick("Keep", "रखें", "ठेवा")
fun Strings.removeN(n: Int): String = pick("Remove $n", "$n हटाएँ", "$n काढा")
fun Strings.removedN(n: Int): String = pick("Removed $n", "$n हटाए गए", "$n काढले")
val Strings.makeAsIs: String get() = pick("Make slips as they are", "ऐसे ही पर्चियाँ बनाएँ", "आहे तशा चिठ्ठ्या बनवा")
