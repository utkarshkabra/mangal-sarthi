package com.utkarshkabra.mangalsarthi.i18n

/* Text for the two sample plans (data/Samples.kt). */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

val Strings.samplesTitle: String get() = pick("See how it works", "ऐप देखकर समझें", "ॲप पाहून समजून घ्या")
val Strings.samplesHelp: String
    get() = pick(
        "Open a ready sample and try anything in it. Every name and number is invented.",
        "तैयार नमूना खोलें और उसमें कुछ भी करके देखें। सब नाम और नंबर काल्पनिक हैं।",
        "तयार नमुना उघडा आणि त्यात काहीही करून पहा. सर्व नावे व नंबर काल्पनिक आहेत.",
    )
val Strings.sampleWedding: String get() = pick("See a sample wedding", "नमूना विवाह देखें", "नमुना विवाह पहा")
val Strings.sampleYatra: String get() = pick("See a sample yatra", "नमूना यात्रा देखें", "नमुना यात्रा पहा")
val Strings.sampleTag: String get() = pick("Sample", "नमूना", "नमुना")
val Strings.sampleNote: String
    get() = pick(
        "This is a sample. All names and numbers are invented, so there are no reminders or calls. Change anything you like.",
        "यह नमूना है। सब नाम और नंबर काल्पनिक हैं, इसलिए रिमाइंडर और कॉल नहीं होंगे। कुछ भी बदलकर देखें।",
        "हा नमुना आहे. सर्व नावे व नंबर काल्पनिक आहेत, म्हणून रिमाइंडर आणि कॉल होणार नाहीत. काहीही बदलून पहा.",
    )
val Strings.sampleNumber: String
    get() = pick(
        "This is an invented number. In your own plan this opens the call or WhatsApp chat.",
        "यह काल्पनिक नंबर है। आपकी अपनी योजना में यहाँ से कॉल या WhatsApp चैट खुलेगी।",
        "हा काल्पनिक नंबर आहे. तुमच्या स्वतःच्या योजनेत येथून कॉल किंवा WhatsApp चॅट उघडेल.",
    )
val Strings.sampleRestart: String get() = pick("Start the sample again", "नमूना फिर से शुरू करें", "नमुना पुन्हा सुरू करा")
val Strings.sampleRestartHelp: String
    get() = pick("Everything you changed in it goes, and it is as it was at first.", "आपके किए बदलाव हट जाएँगे और यह पहले जैसा हो जाएगा।", "तुम्ही केलेले बदल निघून जातील आणि तो पहिल्यासारखा होईल.")
val Strings.sampleDelete: String get() = pick("Delete the sample", "नमूना हटाएँ", "नमुना काढून टाका")
val Strings.sampleDeleteHelp: String
    get() = pick("You can open it again any time from \"New occasion\".", "इसे \"नया आयोजन\" से कभी भी फिर खोल सकते हैं।", "तो \"नवीन समारंभ\" मधून कधीही पुन्हा उघडता येईल.")
val Strings.sampleFailed: String get() = pick("The sample could not be opened.", "नमूना नहीं खुल पाया।", "नमुना उघडता आला नाही.")
