package com.utkarshkabra.mangalsarthi.i18n

/*
 * Text for the quiet-night reminders and the "tomorrow morning" summary.
 * Kept as extensions on Strings so each language's text sits together here.
 */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

val Strings.greeting: String
    get() = pick("🙏 Jai Shri Ganesh 🙏", "🙏 जय श्री गणेश 🙏", "🙏 जय श्री गणेश 🙏")

/** Added after the day label: "कल 20/11 सुबह". */
val Strings.morningPart: String
    get() = pick("morning", "सुबह", "सकाळची")

/** "कल 20/11 सुबह" -> "कल 20/11 सुबह की व्यवस्था". */
val Strings.digestTitle: (String) -> String
    get() = when (code) {
        "hi" -> { d -> "$d की व्यवस्था" }
        "mr" -> { d -> "$d व्यवस्था" }
        else -> { d -> "Plan for $d" }
    }

val Strings.nDigestTitle: String
    get() = pick("🌙 Tomorrow morning's plan", "🌙 कल सुबह की सूचना", "🌙 उद्या सकाळची सूचना")

val Strings.nTomorrowAt: (String) -> String
    get() = when (code) {
        "hi" -> { t -> "कल $t" }
        "mr" -> { t -> "उद्या $t" }
        else -> { t -> "Tomorrow $t" }
    }

val Strings.shareDayPlan: String
    get() = pick("Share a day's plan", "दिन का पूरा प्लान भेजें", "दिवसाचा संपूर्ण प्लान पाठवा")

val Strings.shareDayPlanHelp: String
    get() = pick(
        "All duties of one day, in time order, in one WhatsApp message",
        "एक दिन की सारी ड्यूटी, समय के क्रम में, एक WhatsApp मैसेज में",
        "एका दिवसाच्या सर्व जबाबदाऱ्या, वेळेनुसार, एका WhatsApp मेसेजमध्ये",
    )

val Strings.morningOnly: String
    get() = pick("Morning (till 12 noon)", "सुबह (दोपहर 12 बजे तक)", "सकाळी (दुपारी 12 पर्यंत)")

val Strings.fullDay: String
    get() = pick("Whole day", "पूरा दिन", "संपूर्ण दिवस")

val Strings.nothingThatDay: String
    get() = pick("No duties on this day", "इस दिन कोई ड्यूटी नहीं", "या दिवशी कोणतीही जबाबदारी नाही")

val Strings.quietNight: String
    get() = pick("No reminders late at night", "देर रात रिमाइंडर नहीं", "उशिरा रात्री रिमाइंडर नको")

val Strings.quietNightHelp: String
    get() = pick(
        "Reminders that would ring between 11 PM and 5 AM come the evening before at 9 PM instead. Organisers get one \"tomorrow morning\" summary at 9 PM to share in the group.",
        "रात 11 से सुबह 5 बजे के बीच वाले रिमाइंडर एक दिन पहले रात 9 बजे आएंगे। आयोजक को रात 9 बजे \"कल सुबह की सूचना\" मिलेगी, जिसे ग्रुप में भेज सकते हैं।",
        "रात्री 11 ते सकाळी 5 दरम्यानचे रिमाइंडर आदल्या रात्री 9 वाजता येतील. आयोजकाला रात्री 9 वाजता \"उद्या सकाळची सूचना\" मिळेल, जी ग्रुपमध्ये पाठवता येईल.",
    )
