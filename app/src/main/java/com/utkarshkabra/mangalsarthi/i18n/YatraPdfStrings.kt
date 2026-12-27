package com.utkarshkabra.mangalsarthi.i18n

/* Text for the yatra PDFs: coach list, group-wise list, kurta list and the full yatri list. */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

val Strings.pdfCoachListHelp: String
    get() = pick("Each train coach by coach: berth, name, mobile, referred by and coach leader; then RAC, waiting and the rest",
        "हर ट्रेन कोच अनुसार: बर्थ, नाम, मोबाइल, किसके द्वारा और कोच लीडर; फिर RAC, वेटिंग और बाकी",
        "प्रत्येक ट्रेन कोचनुसार: बर्थ, नाव, मोबाइल, कोणामार्फत आणि कोच लीडर; नंतर RAC, वेटिंग आणि बाकी")
val Strings.pdfGroups: String get() = pick("List by who referred", "किसके द्वारा: सूची", "कोणामार्फत: यादी")
val Strings.pdfGroupsHelp: String
    get() = pick("One page for each person who referred yatris: their yatris with seats on every train and room",
        "जिनके द्वारा यात्री आए, हर एक का एक पन्ना: उनके यात्री, हर ट्रेन की सीट और कमरा",
        "ज्यांच्यामार्फत यात्री आले, प्रत्येकाचे एक पान: त्यांचे यात्री, प्रत्येक ट्रेनची सीट आणि खोली")
val Strings.pdfKurtaHelp: String
    get() = pick("Totals by size, then every name with size and a box to tick when given",
        "साइज़ अनुसार गिनती, फिर हर नाम साइज़ के साथ और देने पर टिक का खाना",
        "साइजनुसार मोजणी, नंतर प्रत्येक नाव साइजसह आणि दिल्यावर टिकचा रकाना")
val Strings.pdfYatris: String get() = pick("Full yatri list", "पूरी यात्री सूची", "पूर्ण यात्री यादी")
val Strings.pdfYatrisHelp: String
    get() = pick("Everyone by member number: M/F, age, mobile, referred by, seat on each train, room",
        "सब सदस्य नंबर से: M/F, उम्र, मोबाइल, किसके द्वारा, हर ट्रेन की सीट, कमरा",
        "सर्व सदस्य नंबरनुसार: M/F, वय, मोबाइल, कोणामार्फत, प्रत्येक ट्रेनची सीट, खोली")
val Strings.colSeat: String get() = pick("Seat", "सीट", "सीट")
val Strings.colMF: String get() = pick("M/F", "M/F", "M/F")
val Strings.colGroup: String get() = pick("Ref. by", "द्वारा", "मार्फत")
val Strings.colRoom: String get() = pick("Room", "कमरा", "खोली")
val Strings.colCount: String get() = pick("Count", "संख्या", "संख्या")
val Strings.noGroup: String get() = pick("Not written", "नाम नहीं लिखा", "नाव लिहिलेले नाही")
fun Strings.pdfGroupsCount(groups: Int, people: Int): String =
    pick("Referred by $groups people · $people yatris", "$groups लोगों के द्वारा · $people यात्री", "$groups जणांमार्फत · $people यात्री")
fun Strings.pdfYatrisCount(n: Int, men: Int, women: Int): String =
    pick("$n yatris · $men men · $women women", "$n यात्री · $men पुरुष · $women महिलाएँ", "$n यात्री · $men पुरुष · $women महिला")
