package com.utkarshkabra.mangalsarthi.i18n

/*
 * Text for sharing big plans. WhatsApp only makes the first part of a very long link clickable,
 * so big plans travel as plain text that people copy, or share straight into the app.
 */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

/** Shown in the WhatsApp message above the plan text. */
val Strings.copyPlanHelp: String
    get() = pick(
        "Press and hold this message → Copy, then open the Mangal Sarthi app. (Or: hold → Share → Mangal Sarthi)",
        "इस मैसेज को दबाकर रखें → Copy करें, फिर मंगल सारथी ऐप खोलें। (या: दबाकर रखें → Share → Mangal Sarthi)",
        "हा मेसेज दाबून ठेवा → Copy करा, मग मंगल सारथी ॅप उघडा. (किंवा: दाबून ठेवा → Share → Mangal Sarthi)",
    )

/** When a plan arrived cut short (usually a long WhatsApp link that was only partly clickable). */
val Strings.importCut: String
    get() = pick(
        "Only part of the plan arrived. WhatsApp cuts very long links. In WhatsApp, press and hold the message → Copy, then open this app again.",
        "प्लान अधूरा आया है, क्योंकि WhatsApp लंबे लिंक को काट देता है। WhatsApp में मैसेज को दबाकर रखें → Copy करें, फिर यह ऐप दोबारा खोलें।",
        "प्लान अर्धवट आला आहे, कारण WhatsApp लांब लिंक कापतो. WhatsApp मध्ये मेसेज दाबून ठेवा → Copy करा, मग हे ॅप पुन्हा उघडा.",
    )
