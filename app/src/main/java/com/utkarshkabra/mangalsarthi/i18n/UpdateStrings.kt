package com.utkarshkabra.mangalsarthi.i18n

/* Text for the "new version" popup that downloads and installs an update. */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

val Strings.updateTitle: String
    get() = pick("Update available", "नया वर्ज़न आ गया है", "नवीन आवृत्ती आली आहे")

fun Strings.updateBody(version: String): String = pick(
    "Mangal Sarthi $version is ready. Your occasions and plans stay just as they are.",
    "मंगल सारथी का नया वर्ज़न $version आ गया है। आपके सारे आयोजन और प्लान वैसे ही रहेंगे।",
    "मंगल सारथीची नवीन आवृत्ती $version आली आहे. तुमचे सर्व समारंभ आणि प्लॅन तसेच राहतील.",
)

val Strings.updateNow: String
    get() = pick("Update now", "अभी अपडेट करें", "आता अपडेट करा")

val Strings.later: String
    get() = pick("Later", "बाद में", "नंतर")

val Strings.updateDownloading: String
    get() = pick("Downloading the update…", "अपडेट डाउनलोड हो रहा है…", "अपडेट डाउनलोड होत आहे…")

val Strings.updateAllowHelp: String
    get() = pick(
        "Android asks once: turn on \"Allow from this source\" for Mangal Sarthi, then come back here.",
        "Android एक बार पूछेगा: Mangal Sarthi के लिए \"इस स्रोत से अनुमति दें\" चालू करें, फिर यहाँ वापस आएँ।",
        "Android एकदा विचारेल: Mangal Sarthi साठी \"या स्रोतातून परवानगी द्या\" सुरू करा, मग इथे परत या.",
    )

val Strings.updateAllow: String
    get() = pick("Allow", "अनुमति दें", "परवानगी द्या")

val Strings.updateInstallHint: String
    get() = pick(
        "On the next screen, tap \"Update\".",
        "अगली स्क्रीन पर \"Update\" / \"अपडेट करें\" दबाएँ।",
        "पुढच्या स्क्रीनवर \"Update\" / \"अपडेट करा\" दाबा.",
    )

val Strings.updateOpenInstaller: String
    get() = pick("Open installer", "इंस्टॉल खोलें", "इंस्टॉल उघडा")

val Strings.updateFailed: String
    get() = pick(
        "The download didn't finish. Check the internet, or download it from the website.",
        "डाउनलोड पूरा नहीं हुआ। इंटरनेट देखें, या वेबसाइट से डाउनलोड करें।",
        "डाउनलोड पूर्ण झाले नाही. इंटरनेट तपासा, किंवा वेबसाइटवरून डाउनलोड करा.",
    )

val Strings.tryAgain: String
    get() = pick("Try again", "फिर से कोशिश करें", "पुन्हा प्रयत्न करा")
