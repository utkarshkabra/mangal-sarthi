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
        "हा मेसेज दाबून ठेवा → Copy करा, मग मंगल सारथी ॲप उघडा. (किंवा: दाबून ठेवा → Share → Mangal Sarthi)",
    )

/** When a plan arrived cut short (a long link only partly clickable, or only part of a message copied). */
val Strings.importCut: String
    get() = pick(
        "Only part of the plan arrived. Ask the organiser to send it again from the latest Mangal Sarthi: the plan now comes as a file. Tap that file in WhatsApp and choose Mangal Sarthi.",
        "पूरा प्लान नहीं आया। आयोजक से कहें कि मंगल सारथी के नए वर्ज़न से प्लान फिर से भेजें: अब प्लान एक फाइल में आता है। WhatsApp में उस फाइल को दबाएं और मंगल सारथी चुनें।",
        "संपूर्ण प्लान आला नाही. आयोजकाला मंगल सारथीच्या नवीन आवृत्तीतून प्लान पुन्हा पाठवायला सांगा: आता प्लान एका फाइलमध्ये येतो. WhatsApp मध्ये ती फाइल दाबा आणि मंगल सारथी निवडा.",
    )

/** In the WhatsApp message, where a big plan is attached as a file. */
val Strings.fileHelp: String
    get() = pick(
        "📎 The full plan is in the file sent with this message. Tap the file → choose Mangal Sarthi.",
        "📎 पूरा प्लान इस मैसेज के साथ भेजी फाइल में है। फाइल दबाएं → मंगल सारथी चुनें।",
        "📎 संपूर्ण प्लान या मेसेजसोबत पाठवलेल्या फाइलमध्ये आहे. फाइल दाबा → मंगल सारथी निवडा.",
    )

/** First lines of the plan file, for anyone who opens it in another app. */
fun Strings.fileIntro(occasion: String, apk: String): String = pick(
    "Mangal Sarthi plan: $occasion\nOpen this file with the Mangal Sarthi app. Don't have the app? Download it here:\n$apk",
    "मंगल सारथी प्लान: $occasion\nयह फाइल मंगल सारथी ऐप से खोलें। ऐप नहीं है? यहां से डाउनलोड करें:\n$apk",
    "मंगल सारथी प्लान: $occasion\nही फाइल मंगल सारथी ॲपने उघडा. ॲप नाही? इथून डाउनलोड करा:\n$apk",
)
