package com.utkarshkabra.mangalsarthi.i18n

/* Text about names written in Hindi from English. */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

fun Strings.hindiNamesAdded(n: Int): String = pick(
    if (n == 1) "1 name is now written in Hindi. Please check it once in People." else "$n names are now written in Hindi. Please check them once in People.",
    "$n नाम हिंदी में लिखे गए। लोग में एक बार जांच लें।",
    "$n नावे हिंदीत लिहिली. लोक मध्ये एकदा तपासा.",
)

val Strings.writeInHindi: String
    get() = pick("Write in Hindi", "हिंदी में लिखें", "हिंदीत लिहा")
