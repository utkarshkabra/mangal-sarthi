package com.utkarshkabra.mangalsarthi.i18n

import com.utkarshkabra.mangalsarthi.data.Live

/* Text for live sync: going live, the invite links and joining. */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

val Strings.liveMenu: String get() = pick("Make it live", "लाइव करें", "लाइव करा")
val Strings.liveMenuHelp: String
    get() = pick("Changes show on everyone's phone at once", "बदलाव सबके फ़ोन पर तुरंत दिखें", "बदल सर्वांच्या फोनवर लगेच दिसतील")
val Strings.liveLinksMenu: String get() = pick("Send live links", "लाइव लिंक भेजें", "लाइव लिंक पाठवा")
val Strings.liveLinksMenuHelp: String
    get() = pick("Add collaborators and karyakartas", "सहयोगी और कार्यकर्ता जोड़ें", "सहकारी आणि कार्यकर्ते जोडा")
val Strings.liveBadge: String get() = pick("Live", "लाइव", "लाइव")

val Strings.goLiveTitle: String get() = pick("Make this plan live?", "प्लान लाइव करें?", "प्लान लाइव करायचा?")
val Strings.goLiveBody: String
    get() = pick(
        "You and your collaborators can then edit together, and every change shows on everyone's phone at once. No more sending the plan file again and again.\n\n" +
            "The plan is kept on a server in Mumbai, locked. The key is only inside the links you send, so not even the server can read it.",
        "फिर आप और आपके सहयोगी एक साथ बदलाव कर सकेंगे, और हर बदलाव सबके फ़ोन पर तुरंत दिखेगा। प्लान फ़ाइल बार-बार भेजने की ज़रूरत नहीं।\n\n" +
            "प्लान मुंबई के एक सर्वर पर ताले में रखा जाएगा। चाबी सिर्फ़ आपके भेजे लिंक में होती है, इसलिए सर्वर भी इसे पढ़ नहीं सकता।",
        "मग तुम्ही आणि तुमचे सहकारी एकत्र बदल करू शकाल, आणि प्रत्येक बदल सर्वांच्या फोनवर लगेच दिसेल. प्लान फाइल पुन्हा पुन्हा पाठवायची गरज नाही.\n\n" +
            "प्लान मुंबईच्या सर्व्हरवर कुलूपबंद ठेवला जाईल. चावी फक्त तुम्ही पाठवलेल्या लिंकमध्ये असते, त्यामुळे सर्व्हरही तो वाचू शकत नाही.",
    )
val Strings.goLiveButton: String get() = pick("Make live", "लाइव करें", "लाइव करा")
val Strings.goingLive: String get() = pick("Making it live…", "लाइव कर रहे हैं…", "लाइव करत आहोत…")

val Strings.liveLinksTitle: String get() = pick("The plan is live", "प्लान लाइव है", "प्लान लाइव आहे")
val Strings.liveLinksBody: String
    get() = pick(
        "Send each link once. After joining, everyone gets every change by themselves.",
        "हर लिंक एक बार भेजें। जुड़ने के बाद सबको हर बदलाव अपने-आप मिलता रहेगा।",
        "प्रत्येक लिंक एकदा पाठवा. जोडल्यानंतर सर्वांना प्रत्येक बदल आपोआप मिळत राहील.",
    )
val Strings.sendEditLink: String get() = pick("Send the editing link", "बदलने वाला लिंक भेजें", "बदल करणारी लिंक पाठवा")
val Strings.sendEditLinkHelp: String
    get() = pick("Only to collaborators who will change the plan", "सिर्फ़ सहयोगियों को, जो प्लान बदलेंगे", "फक्त प्लान बदलणाऱ्या सहकाऱ्यांना")
val Strings.sendViewLink: String get() = pick("Send the view link", "देखने वाला लिंक भेजें", "पाहण्याची लिंक पाठवा")
val Strings.sendViewLinkHelp: String
    get() = pick("To karyakartas or the group: they can only see", "कार्यकर्ताओं को या ग्रुप में: वे सिर्फ़ देख सकेंगे", "कार्यकर्त्यांना किंवा ग्रुपमध्ये: ते फक्त पाहू शकतील")

fun Strings.liveEditMessage(name: String, link: String, apk: String): String = pick(
    "✏️ *$name* · live plan (you can edit)\n\nThis link is only for you, please don't forward it:\n$link\n\nNo Mangal Sarthi app yet? Get it first: $apk",
    "✏️ *$name* · लाइव प्लान (आप बदल सकते हैं)\n\nयह लिंक सिर्फ़ आपके लिए है, कृपया आगे न भेजें:\n$link\n\nमंगल सारथी ऐप नहीं है? पहले यहाँ से लें: $apk",
    "✏️ *$name* · लाइव प्लान (तुम्ही बदल करू शकता)\n\nही लिंक फक्त तुमच्यासाठी आहे, कृपया पुढे पाठवू नका:\n$link\n\nमंगल सारथी ॲप नाही? आधी इथून घ्या: $apk",
)

fun Strings.liveViewMessage(name: String, link: String, apk: String): String = pick(
    "📋 *$name* · live plan\n\nTap to open it in Mangal Sarthi. Your duties, times and reminders stay up to date by themselves:\n$link\n\nNo app yet? Get it first: $apk",
    "📋 *$name* · लाइव प्लान\n\nदबाकर मंगल सारथी में खोलें। आपकी ड्यूटी, समय और रिमाइंडर अपने-आप अपडेट होते रहेंगे:\n$link\n\nऐप नहीं है? पहले यहाँ से लें: $apk",
    "📋 *$name* · लाइव प्लान\n\nदाबून मंगल सारथीमध्ये उघडा. तुमच्या जबाबदाऱ्या, वेळा आणि रिमाइंडर आपोआप अपडेट होत राहतील:\n$link\n\nॲप नाही? आधी इथून घ्या: $apk",
)

val Strings.tryAgain: String get() = pick("Try again", "फिर से कोशिश करें", "पुन्हा प्रयत्न करा")

val Strings.joinTitle: String get() = pick("Join the live plan", "लाइव प्लान से जुड़ें", "लाइव प्लानशी जोडा")
val Strings.joining: String get() = pick("Joining…", "जुड़ रहे हैं…", "जोडत आहोत…")
val Strings.waitingForPlan: String get() = pick("Getting the plan…", "प्लान आ रहा है…", "प्लान येत आहे…")
val Strings.joinedEdit: String
    get() = pick("You've joined. You can edit this plan.", "आप जुड़ गए। आप इस प्लान में बदलाव कर सकते हैं।", "तुम्ही जोडले गेलात. तुम्ही या प्लानमध्ये बदल करू शकता.")
val Strings.joinedView: String
    get() = pick("You've joined. The plan will keep itself up to date.", "आप जुड़ गए। प्लान अपने-आप अपडेट होता रहेगा।", "तुम्ही जोडले गेलात. प्लान आपोआप अपडेट होत राहील.")

fun Strings.liveProblem(p: Live.Problem?): String = when (p) {
    Live.Problem.NOT_SET_UP -> pick("Live sync isn't switched on in this version of the app.", "इस ऐप में लाइव अभी चालू नहीं है।", "या ॲपमध्ये लाइव अजून चालू नाही.")
    Live.Problem.OFFLINE -> pick("No internet. Switch it on and try again.", "इंटरनेट नहीं मिला। इंटरनेट चालू करके फिर कोशिश करें।", "इंटरनेट मिळाले नाही. इंटरनेट चालू करून पुन्हा प्रयत्न करा.")
    Live.Problem.REFUSED -> pick(
        "The server didn't allow it. The link may be old, or someone else may have already made this plan live.",
        "सर्वर ने अनुमति नहीं दी। हो सकता है लिंक पुराना हो, या यह प्लान किसी और ने पहले ही लाइव कर दिया हो।",
        "सर्व्हरने परवानगी दिली नाही. लिंक जुनी असू शकते, किंवा हा प्लान आधीच दुसऱ्या कोणी लाइव केला असेल.",
    )
    Live.Problem.BAD_LINK -> pick("This link is incomplete. Ask the sender to send it again.", "यह लिंक अधूरा है। भेजने वाले से दोबारा भेजने को कहें।", "ही लिंक अपूर्ण आहे. पाठवणाऱ्याला पुन्हा पाठवायला सांगा.")
    null -> pick("Something went wrong. Please try again.", "कुछ गड़बड़ हुई। फिर से कोशिश करें।", "काहीतरी चुकले. पुन्हा प्रयत्न करा.")
}
