package com.utkarshkabra.mangalsarthi.data

/*
 * Ready yatra plans for the "यात्रा" side of the new-plan screen. They follow the kinds of work in a real
 * group yatra: only the work and the things to arrange are kept, never people's names, phones or places.
 */
object YatraTemplates {

    // Day 0 is the day the yatra leaves. Trains and buses are added on the yatra screen.

    private val yatraVendors = listOf(
        "बस / ट्रेवल्स" to "Bus / travels",
        "कुली" to "Coolie",
        "ऑटो / रिक्शा" to "Auto / rickshaw",
        "धर्मशाला / भवन" to "Dharamshala / bhavan",
        "हलवाई" to "Halwai",
        "दूध वाला" to "Milk",
        "टेंट व डेकोरेशन" to "Tent and decoration",
        "साउंड" to "Sound",
        "बैंड वाला" to "Band",
        "पंडितजी" to "Pandit-ji",
    )

    private val trainKit = listOf("डिस्पोज़ेबल प्लेट", "गिलास", "चम्मच", "नैपकिन", "कचरा थैली", "पानी बोतल")
    private val medicineKit = listOf("बुखार की दवाई", "सर्दी-खांसी", "पेट दर्द", "ओआरएस", "बैंड-एड", "बाम", "बीपी / शुगर की दवाई (यात्री अपनी)")
    private val roomKit = listOf("साबुन", "पानी बोतल", "नैपकिन", "टॉयलेट क्लीनर", "कचरा थैली")

    val tirthYatra = Template(
        id = "tirth_yatra_train",
        hi = "तीर्थ यात्रा (ट्रेन से, कई पड़ाव)",
        en = "Pilgrimage by train (several stops)",
        descHi = "तैयारी, रवाना, हर पड़ाव पर ठहरना-भोजन-दर्शन, पाठ / धार्मिक कार्यक्रम और वापसी — किट और सामग्री के साथ",
        descEn = "Preparation, departure, stay-meals-darshan at each stop, a paath or religious programme and the return, with kits and samagri",
        vendors = yatraVendors,
        events = listOf(
            TEvent(
                "तैयारी (रवाना से पहले)", "Preparation (before leaving)", day = -10,
                duties = listOf(
                    TDuty("यात्री सूची (मोबाइल, आधार के अंतिम 4 अंक)", "Yatri list (mobile, last 4 of Aadhaar)", dayTo = -3),
                    TDuty("टिकट चार्ट (कोच अनुसार)", "Ticket chart (coach-wise)", dayTo = -3,
                        items = listOf("जाने के टिकट", "वापसी के टिकट", "कोच लीडर तय करना")),
                    TDuty("भोजन मेन्यू तय करना", "Decide the food menu", dayTo = -5),
                    TDuty("ड्रेस कोड", "Dress code", dayTo = -5),
                    TDuty("दवाई किट", "Medicine kit", dayFrom = -3, dayTo = -1, items = medicineKit),
                    TDuty("ट्रेन किट तैयार करना", "Get the train kit ready", dayFrom = -3, dayTo = -1, items = trainKit),
                    TDuty("टॉयलेटरी किट तैयार करना", "Get the toiletry kit ready", dayFrom = -3, dayTo = -1,
                        items = listOf("साबुन", "टूथपेस्ट", "तौलिया", "टिश्यू", "सैनिटाइज़र")),
                    TDuty("पानी व्यवस्था", "Drinking water", dayFrom = -3, dayTo = -1,
                        items = listOf("ट्रेन में", "ठहरने की जगह पर", "रास्ते में")),
                    TDuty("स्वागत दुपट्टे व रिटर्न गिफ्ट", "Welcome dupattas and return gifts", dayTo = -2),
                ),
            ),
            TEvent(
                "रवाना", "Departure", day = 0,
                duties = listOf(
                    TDuty("स्टेशन तक बस व्यवस्था", "Bus to the station"),
                    TDuty("कुली व्यवस्था", "Coolies at the station"),
                    TDuty("दूध व्यवस्था", "Milk for the journey"),
                    TDuty("हाजिरी (सब यात्री पहुंचे)", "Head count (everyone has come)"),
                ),
            ),
            TEvent(
                "पहला पड़ाव", "First stop", day = 1,
                duties = listOf(
                    TDuty("कुली व बस / ऑटो (स्टेशन से)", "Coolies and bus / auto from the station"),
                    TDuty("रूम चार्ट व रूम आवंटन", "Room chart and room allotment", items = listOf("रूम लिस्ट", "चाबियां", "दरवाज़े पर नाम की पर्ची")),
                    TDuty("रूम किट", "Room kit", items = roomKit),
                    TDuty("भोजन (शाम)", "Dinner", time = "19:30"),
                    TDuty("चाय, दूध, नाश्ता", "Tea, milk and breakfast", time = "07:00"),
                    TDuty("दर्शन के लिए ऑटो", "Autos for darshan"),
                    TDuty("अगले सफ़र के लिए फूड किट", "Food kit for the next ride", items = listOf("भोजन पैकेट", "पानी बोतल", "नमकीन / फल")),
                ),
            ),
            TEvent(
                "मुख्य धाम · दर्शन", "Main dham · darshan", day = 2,
                duties = listOf(
                    TDuty("रूम सूची जांचना", "Check the room list"),
                    TDuty("रूम किट रखना", "Put out room kits", items = roomKit),
                    TDuty("गीज़र, लिफ्ट, जनरेटर जांच", "Check geyser, lift and generator"),
                    TDuty("हाउसकीपिंग व सफाई", "Housekeeping and cleaning"),
                    TDuty("हलवाई तय करना", "Fix the halwai"),
                    TDuty("चाय-बिस्किट", "Tea and biscuits", time = "16:30"),
                    TDuty("भोजन (शाम)", "Dinner", time = "19:30"),
                    TDuty("दूध व्यवस्था", "Milk"),
                    TDuty("दर्शन व्यवस्था", "Darshan arrangements", items = listOf("दर्शन का समय / पास", "ऑटो / रिक्शा", "हाजिरी")),
                    TDuty("हॉल सजावट", "Hall decoration"),
                    TDuty("प्रभात फेरी", "Prabhat pheri", time = "06:00",
                        items = listOf("रूट तय करना", "ठेला", "माइक", "स्पीकर", "दुपट्टे")),
                    TDuty("शोभा यात्रा (बैंड बुकिंग)", "Shobha yatra (band booking)"),
                ),
            ),
            TEvent(
                "पाठ / धार्मिक कार्यक्रम", "Paath / religious programme", day = 3, time = "09:00",
                duties = listOf(
                    TDuty("पंडितजी की व्यवस्था", "Pandit-ji"),
                    TDuty("साउंड", "Sound"),
                    TDuty("टेंट व सजावट", "Tent and decoration",
                        items = listOf("स्टेज / तख्ता", "भगवान का दरबार", "फूल सजावट", "फ्लेक्स / बैनर", "कुर्सियां", "सफ़ेद चादर", "कारपेट", "कनात", "लाइट")),
                    TDuty("पूजा सामग्री", "Pooja samagri",
                        items = listOf("ग्रंथ / पुस्तक", "भगवान की तस्वीर", "माला", "फूल", "अगरबत्ती", "नारियल", "कलश", "दीपक", "घी", "रूई")),
                    TDuty("पाठ का अन्य सामान", "Other things for the paath",
                        items = listOf("गुड़", "काली मिर्च", "चंदन", "इत्र", "मंजीरे", "ढोलक", "टेप", "कैंची", "मार्कर", "पेन", "कागज़", "प्रसाद", "प्रसाद पाउच", "नैपकिन")),
                    TDuty("पाठ की ड्यूटी सूची", "Duty list for the paath"),
                    TDuty("नाश्ता", "Breakfast", time = "08:00"),
                    TDuty("भोजन (दोपहर)", "Lunch", time = "13:00"),
                    TDuty("हाई-टी", "High tea", time = "16:30"),
                    TDuty("भोजन (शाम)", "Dinner", time = "19:30"),
                    TDuty("चाय-दूध काउंटर", "Tea and milk counter"),
                    TDuty("फेटे बंधवाना", "Phetas"),
                    TDuty("पाठ का सामान पैक करना", "Pack the paath things"),
                ),
            ),
            TEvent(
                "वापसी", "Return", day = 4,
                duties = listOf(
                    TDuty("ठहरने की जगह से स्टेशन तक वाहन", "Vehicles to the station"),
                    TDuty("कुली व्यवस्था", "Coolies"),
                    TDuty("ट्रैवल किट तैयार", "Travel kit ready", items = trainKit),
                    TDuty("स्टेशन से घर तक बस", "Bus from the station home"),
                    TDuty("बस किट", "Bus kit", items = listOf("पानी बोतल", "नाश्ता", "कचरा थैली")),
                    TDuty("रिटर्न गिफ्ट", "Return gifts"),
                    TDuty("हाजिरी (सब यात्री पहुंचे)", "Head count (everyone is back)"),
                ),
            ),
        ),
    )

    val dayYatra = Template(
        id = "day_yatra_bus",
        hi = "एक दिन की यात्रा (बस से)",
        en = "One-day trip by bus",
        descHi = "बस बुकिंग, नाश्ता-भोजन पैकेट, दर्शन और वापसी की हाजिरी",
        descEn = "Bus booking, breakfast and meal packets, darshan and the head count on return",
        vendors = listOf("बस / ट्रेवल्स" to "Bus / travels", "हलवाई" to "Halwai"),
        events = listOf(
            TEvent(
                "तैयारी", "Preparation", day = -5,
                duties = listOf(
                    TDuty("यात्री सूची", "Yatri list", dayTo = -2),
                    TDuty("बस बुकिंग", "Book the bus", dayTo = -3),
                    TDuty("नाश्ता व भोजन पैकेट", "Breakfast and meal packets", dayFrom = -1),
                    TDuty("पानी व्यवस्था", "Drinking water", dayFrom = -1, items = listOf("पानी बोतल", "पानी का कैन")),
                    TDuty("दवाई किट", "Medicine kit", dayFrom = -1, items = medicineKit),
                ),
            ),
            TEvent(
                "यात्रा का दिन", "The day", day = 0, time = "06:00",
                duties = listOf(
                    TDuty("हाजिरी (बस में बैठते समय)", "Head count when boarding", time = "06:00"),
                    TDuty("नाश्ता", "Breakfast", time = "08:00"),
                    TDuty("दर्शन व्यवस्था", "Darshan"),
                    TDuty("भोजन (दोपहर)", "Lunch", time = "13:00"),
                    TDuty("हाजिरी (वापसी से पहले)", "Head count before return"),
                ),
            ),
        ),
    )

    /** The old "नई यात्रा" card used the id "yatra"; it is now the blank yatra. */
    val blankYatra = Template(
        "yatra", "खाली यात्रा", "Blank yatra",
        "सफ़र, ठहरना और काम खुद से जोड़ें", "Add your own rides, stays and work",
        emptyList(),
    )

    val all = listOf(tirthYatra, dayYatra, blankYatra)

    fun isYatra(t: Template) = all.any { it.id == t.id }

    /** A plan from a yatra template, marked as a yatra. */
    fun apply(t: Template, name: String, firstDay: java.time.LocalDate, lang: String, now: Long): Occasion =
        Templates.apply(t, name, firstDay, lang, now).copy(kind = Occasion.YATRA)
}
