package com.utkarshkabra.mangalsarthi.i18n

/* Text for the yatra home screen and the ways into it. */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

val Strings.yatraPlan: String get() = pick("Yatra plan", "यात्रा की योजना", "यात्रेची योजना")
val Strings.newYatra: String get() = pick("New yatra", "नई यात्रा", "नवी यात्रा")
val Strings.newYatraHelp: String
    get() = pick(
        "Trains and buses with food stops, dharamshala rooms, yatris and the work list in one place.",
        "ट्रेन-बस और खाने के स्टेशन, धर्मशाला के कमरे, यात्री और काम की सूची — सब एक जगह।",
        "ट्रेन-बस आणि जेवणाची स्टेशन, धर्मशाळेच्या खोल्या, यात्री आणि कामांची यादी — सर्व एकाच ठिकाणी.",
    )
val Strings.yatraName: String get() = pick("Yatra name", "यात्रा का नाम", "यात्रेचे नाव")
val Strings.yatraNameHint: String get() = pick("e.g. Mahakal yatra", "जैसे महाकाल यात्रा", "उदा. महाकाल यात्रा")
val Strings.yatraFirstDay: String get() = pick("First day of the yatra", "यात्रा का पहला दिन", "यात्रेचा पहिला दिवस")
val Strings.yatraRoute: String get() = pick("Route", "रास्ता", "मार्ग")
val Strings.yatraStays: String get() = pick("Stay", "ठहरना", "मुक्काम")
val Strings.yatraWork: String get() = pick("Work by stage", "काम हिस्सों में", "टप्प्यानुसार कामे")
val Strings.yatris: String get() = pick("Yatris", "यात्री", "यात्री")
val Strings.nextFood: String get() = pick("Next food stop", "अगला खाना", "पुढचे जेवण")
val Strings.openYatra: String get() = pick("Open yatra plan", "यात्रा की योजना खोलें", "यात्रेची योजना उघडा")
fun Strings.yatraSummary(rides: Int, places: Int, tasks: Int, done: Int): String = pick(
    "$rides rides · $places places · $done of $tasks tasks done",
    "$rides सफ़र · $places जगह · $tasks में से $done काम हो गए",
    "$rides प्रवास · $places ठिकाणे · $tasks पैकी $done कामे झाली",
)
fun Strings.stayLine(rooms: Int, beds: Int, placed: Int): String = pick(
    "$rooms rooms · $beds beds · $placed placed",
    "$rooms कमरे · $beds बिस्तर · $placed को कमरा मिला",
    "$rooms खोल्या · $beds बेड · $placed जणांना खोली",
)
fun Strings.yatrisLine(people: Int, waiting: Int): String = pick(
    "$people people · $waiting without a room",
    "$people लोग · $waiting बिना कमरे",
    "$people लोक · $waiting खोलीशिवाय",
)
val Strings.noPlacesYet: String
    get() = pick(
        "No dharamshala yet: add one in Arrangements → Stay, or fill from Excel.",
        "अभी कोई धर्मशाला नहीं: व्यवस्था → ठहरना में जोड़ें, या Excel से भरें।",
        "अजून धर्मशाळा नाही: व्यवस्था → मुक्काम मध्ये जोडा, किंवा Excel मधून भरा.",
    )
val Strings.noRidesShort: String get() = pick("No train or bus yet", "अभी कोई ट्रेन या बस नहीं", "अजून ट्रेन किंवा बस नाही")
val Strings.yatrasTitle: String get() = pick("Yatras", "यात्राएँ", "यात्रा")
val Strings.fullPlan: String get() = pick("Full plan", "पूरी योजना", "पूर्ण योजना")

/* The two kinds of plan on the "new plan" screen. */
val Strings.kindEvent: String get() = pick("Event", "कार्यक्रम", "कार्यक्रम")
val Strings.kindYatra: String get() = pick("Yatra", "यात्रा", "यात्रा")
val Strings.kindEventHelp: String
    get() = pick(
        "Weddings, griha pravesh, katha and other functions, with duties and samagri.",
        "विवाह, गृह प्रवेश, कथा और दूसरे कार्यक्रम — काम और सामग्री के साथ।",
        "विवाह, गृहप्रवेश, कथा आणि इतर कार्यक्रम — कामे आणि साहित्यासह.",
    )
fun Strings.stagesTasks(stages: Int, tasks: Int): String = pick(
    "$stages stages · $tasks tasks",
    "$stages हिस्से · $tasks काम",
    "$stages टप्पे · $tasks कामे",
)
