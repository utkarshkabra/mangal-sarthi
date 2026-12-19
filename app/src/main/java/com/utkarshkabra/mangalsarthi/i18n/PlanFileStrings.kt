package com.utkarshkabra.mangalsarthi.i18n

/* Text for opening a ready plan file (.msplan) or an Excel pack. */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

val Strings.planTitle: String get() = pick("Fill from a file", "फ़ाइल से भरें", "फाइलमधून भरा")
val Strings.planOpen: String get() = pick("Open a plan file", "योजना फ़ाइल खोलें", "योजना फाइल उघडा")
val Strings.planOpenHelp: String
    get() = pick(
        "Got a ready plan file? Open it and everything in it comes in at once.",
        "तैयार योजना फ़ाइल है? खोलें, उसमें जो कुछ है सब एक साथ आ जाएगा।",
        "तयार योजना फाइल आहे? उघडा, त्यातील सर्व एकदम येईल.",
    )
val Strings.planHelp: String
    get() = pick(
        "Choose a plan file (.msplan) or an Excel file. You see everything in it first; nothing is added until you press Add. It only adds and fills in blanks, it never deletes or changes what is already there.",
        "योजना फ़ाइल (.msplan) या Excel फ़ाइल चुनें। पहले उसमें जो है वह दिखेगा; \"जोड़ें\" दबाने तक कुछ नहीं जुड़ता। यह सिर्फ़ जोड़ती है और खाली जगह भरती है — जो पहले से है उसे न हटाती है, न बदलती है।",
        "योजना फाइल (.msplan) किंवा Excel फाइल निवडा. आधी त्यातील सर्व दिसेल; \"जोडा\" दाबेपर्यंत काही जोडले जात नाही. ही फक्त जोडते आणि रिकाम्या जागा भरते — आधीचे काही हटवत किंवा बदलत नाही.",
    )
val Strings.planPick: String get() = pick("Choose file", "फ़ाइल चुनें", "फाइल निवडा")
val Strings.planFailed: String
    get() = pick(
        "Could not read this file. Choose a .msplan plan file or an .xlsx Excel file.",
        "यह फ़ाइल नहीं पढ़ी जा सकी। .msplan योजना फ़ाइल या .xlsx Excel फ़ाइल चुनें।",
        "ही फाइल वाचता आली नाही. .msplan योजना फाइल किंवा .xlsx Excel फाइल निवडा.",
    )
fun Strings.planYatrisLine(names: Int, people: Int): String =
    pick("$names names · $people people", "$names नाम · $people लोग", "$names नावे · $people लोक")
fun Strings.planWillCreate(name: String): String = pick("A new plan will be made: $name", "नई योजना बनेगी: $name", "नवी योजना बनेल: $name")
fun Strings.planWillAdd(name: String): String = pick("Will be added to: $name", "इसमें जुड़ेगा: $name", "यात जोडले जाईल: $name")
val Strings.planAddTo: String get() = pick("Add this plan file to", "यह योजना फ़ाइल किसमें जोड़ें?", "ही योजना फाइल कशात जोडायची?")
val Strings.planMakeNew: String get() = pick("Make a new plan from it", "इससे नई योजना बनाएं", "यातून नवी योजना बनवा")
fun Strings.planYatrisAdded(n: Int): String = pick("$n yatris added", "$n यात्री जुड़े", "$n यात्री जोडले")

/* Sending the whole plan as one file (a copy to keep, or for someone who prepares updates). */
val Strings.exportPlan: String get() = pick("Send plan as a file", "योजना फ़ाइल भेजें", "योजना फाइल पाठवा")
val Strings.exportPlanHelp: String
    get() = pick(
        "The whole plan in one file: keep it as a copy, or send it to whoever prepares your updates",
        "पूरी योजना एक फ़ाइल में — कॉपी रखें, या जो अपडेट बनाता है उसे भेजें",
        "पूर्ण योजना एका फाइलमध्ये — प्रत ठेवा, किंवा अपडेट बनवणाऱ्याला पाठवा",
    )
