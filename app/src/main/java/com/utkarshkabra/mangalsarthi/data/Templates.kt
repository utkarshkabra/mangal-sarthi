package com.utkarshkabra.mangalsarthi.data

import java.time.LocalDate

/*
 * Built-in plans. Day numbers are relative to the main day (0 = phere / main function day).
 * The Marwari / Maheshwari wedding is based on a real family's duty list: only the duties and the items
 * to arrange are kept, never people's names or phone numbers.
 */

data class TDuty(
    val hi: String,
    val en: String,
    val time: String = "",
    val dayFrom: Int? = null,
    val dayTo: Int? = null,
    val items: List<String> = emptyList(),
    /** 0 = bride's side, 1 = groom's side, -1 = both */
    val family: Int = -1,
)

data class TEvent(
    val hi: String,
    val en: String,
    val day: Int,
    val time: String = "",
    val general: Boolean = false,
    val duties: List<TDuty> = emptyList(),
)

data class Template(
    val id: String,
    val hi: String,
    val en: String,
    val descHi: String,
    val descEn: String,
    val events: List<TEvent>,
    val vendors: List<Pair<String, String>> = emptyList(),
    val familiesHi: List<String> = emptyList(),
    val familiesEn: List<String> = emptyList(),
)

object Templates {

    private val weddingVendors = listOf(
        "भवन / हॉल" to "Venue / hall",
        "होटल" to "Hotel",
        "पंडितजी" to "Pandit-ji",
        "मंडप, साउंड, डेकोरेशन" to "Mandap, sound, decoration",
        "घोड़ी एवं घोड़ी गहना" to "Ghodi (mare) and jewellery",
        "बैंड वाला" to "Band",
        "ढोल वाला" to "Dhol",
        "फेटा / साफा वाला" to "Safa / pheta",
        "कुम्हार" to "Kumhar (potter)",
        "सिक्योरिटी" to "Security",
        "फोटोग्राफर" to "Photographer",
        "हलवाई एवं केटरर्स" to "Halwai and caterers",
        "आइसक्रीम" to "Ice cream",
        "जूस वाला" to "Juice",
        "टैक्सी / टेम्पो" to "Taxi / tempo",
        "सलून" to "Salon",
    )

    val marwariWedding = Template(
        id = "marwari_wedding",
        hi = "मारवाड़ी / माहेश्वरी विवाह",
        en = "Marwari / Maheshwari wedding",
        descHi = "गणेश निमंत्रण से पाणिग्रहण तक: विनायक, मायरा, निकासी, सामेला, तोरण और रोज़ की चाय-नाश्ता-भोजन व्यवस्था",
        descEn = "From Ganesh nimantran to panigrahan: Vinayak, Mayra, Nikasi, Samela, Toran, plus daily tea, breakfast and meals",
        familiesHi = listOf("वधू पक्ष", "वर पक्ष"),
        familiesEn = listOf("Bride's side", "Groom's side"),
        vendors = weddingVendors,
        events = listOf(
            TEvent(
                "श्री गणेशजी महाराज को निमंत्रण", "Ganesh-ji nimantran", day = -10,
                duties = listOf(
                    TDuty("गणेश निमंत्रण व्यवस्था", "Ganesh nimantran arrangements",
                        items = listOf("मांगलिक", "चूरमा लड्डू", "नारियल", "माला", "पत्रिका")),
                ),
            ),
            TEvent(
                "सामान्य व्यवस्था", "Throughout the occasion", day = -6, general = true,
                duties = listOf(
                    TDuty("रूम तैयार करना", "Prepare rooms", dayFrom = -6,
                        items = listOf("विनायकजी फोटो", "रूम किट", "पानी बोतल", "नैपकिन", "मीटर रीडिंग", "कलश")),
                    TDuty("भोजन व्यवस्था एवं भगवान के भोग", "Meals and bhog for Bhagwan", dayFrom = -5, dayTo = 0),
                    TDuty("भवन संपूर्ण व्यवस्था", "Full venue arrangements", dayFrom = -3,
                        items = listOf("रूम किट", "बास्केट व पानी", "सफाई", "मीटर रीडिंग")),
                    TDuty("होटल व्यवस्था", "Hotel arrangements", dayFrom = -2, family = 1,
                        items = listOf("रूम लिस्ट", "चाबियां", "रूम किट", "पानी बोतल")),
                    TDuty("रूम आवंटन व्यवस्था", "Room allocation", dayFrom = -2,
                        items = listOf("रूम लिस्ट (किसको कौन सा रूम)", "दरवाज़े पर नाम की पर्ची", "चाबियां")),
                    TDuty("यातायात (वाहन) व्यवस्था", "Transport (vehicles)", dayFrom = -2,
                        items = listOf("गाड़ियों की सूची", "ड्राइवर के नंबर", "स्टेशन / बस स्टैंड पिकअप लिस्ट")),
                    TDuty("टेंट, स्टेज, साउंड, डेकोरेशन व्यवस्था", "Tent, stage, sound and decoration", dayFrom = -2,
                        items = listOf("मंडप", "स्टेज", "साउंड सिस्टम", "लाइट", "कुर्सियां", "डेकोरेशन")),
                    TDuty("चाय व्यवस्था", "Tea", time = "06:00", dayFrom = -1, dayTo = 1,
                        items = listOf("चाय", "दूध", "कॉफी", "बिस्किट", "खारी")),
                    TDuty("अल्पाहार व्यवस्था", "Breakfast", time = "08:00", dayFrom = -1, dayTo = 1),
                    TDuty("भोजन व्यवस्था (दोपहर)", "Lunch", time = "12:30", dayFrom = -1, dayTo = 1),
                    TDuty("हाई-टी व्यवस्था", "High tea", time = "16:30", dayFrom = -1, dayTo = 1),
                    TDuty("भोजन व्यवस्था (शाम)", "Dinner", time = "19:00", dayFrom = -2, dayTo = 0),
                    TDuty("पेरावणी (पेरावणी सामान)", "Peravani (gifts)", dayFrom = 0,
                        items = listOf("पेरावणी सामान की सूची", "चौरंग", "गादी व कुर्सियां", "चाय पानी", "ढोली", "फोटोग्राफर")),
                    TDuty("पुष्प एवं पुष्प हार व्यवस्था", "Flowers and garlands", dayFrom = -1,
                        items = listOf("विनायक के पुष्प व हार", "कलश के पुष्प व माला", "सामेला के हार", "पाणिग्रहण के हार")),
                    TDuty("साफा व्यवस्था (निकासी)", "Safa for nikasi", dayFrom = 0, family = 1,
                        items = listOf("साफे (फेटा वाले से)", "साफा बांधने वाला", "दूल्हे का साफा व कलंगी")),
                    TDuty("रिमाइंडर व्यवस्था एवं संपूर्ण देखरेख", "Reminders and overall supervision", dayFrom = -10, dayTo = 0),
                ),
            ),
            TEvent(
                "मेहमानों की स्वागत व्यवस्था", "Welcoming guests", day = -2, time = "19:00",
                duties = listOf(
                    TDuty("मेहमान स्वागत", "Guest welcome", family = 1,
                        items = listOf("कुंकुम तिलक", "मांगलिक", "स्वागत गुलाब पुष्प", "बुके", "पानी बोतल", "ड्राय फ्रूट्स", "ढोल")),
                ),
            ),
            TEvent(
                "भजन एवं छप्पन भोग", "Bhajan and chhappan bhog", day = -2, time = "15:00",
                duties = listOf(
                    TDuty("भजन एवं छप्पन भोग व्यवस्था", "Bhajan and chhappan bhog arrangements",
                        items = listOf("गादी", "चादर", "स्टेज", "भगवान की फोटो", "माला", "पूजा थाली", "पुष्प")),
                ),
            ),
            TEvent(
                "विनायक", "Vinayak", day = -1, time = "07:15",
                duties = listOf(
                    TDuty("विनायक व्यवस्था", "Vinayak arrangements", family = 0,
                        items = listOf(
                            "मांगलिक गुड़ 500 ग्राम", "चांदी का सिक्का", "राखी", "पीटी", "पाटा", "विनायकजी का पाना",
                            "लापसी (हलवाई से)", "प्लेन पेपर", "टेप", "तणी", "कलश व विनायक (कुम्हार से)", "मेहंदी कोन",
                            "दीपक", "रूई", "घी", "खाजा (हलवाई से)", "बिरद बड़ा के लिए मूंग दाल पीसी हुई",
                            "विनायकजी के वस्त्र", "तणी के लिए कपड़ा", "पूजा का सामान", "न्यौता व चूड़ी चांदी की",
                            "लखदण", "पंडितजी", "ढोली", "कुम्हार", "फोटोग्राफर",
                        )),
                    TDuty("वर पक्ष संपूर्ण व्यवस्था (विनायक, मायरा, निकासी, कलश)", "Groom's side: Vinayak, Mayra, Nikasi, Kalash", family = 1),
                ),
            ),
            TEvent(
                "कलश", "Kalash", day = -1, time = "09:30",
                duties = listOf(
                    TDuty("कलश व्यवस्था", "Kalash arrangements",
                        items = listOf("कलश (कुम्हार से)", "नारियल", "आम के पत्ते", "मोली", "कुंकुम", "पूजा थाली",
                            "कलश के लिए माला", "दरी व पानी", "ढोली", "फोटोग्राफर")),
                ),
            ),
            TEvent(
                "मायरा", "Mayra", day = -1, time = "15:00",
                duties = listOf(
                    TDuty("मायरा व्यवस्था (वधू पक्ष)", "Mayra arrangements (bride's side)", family = 0,
                        items = listOf(
                            "पूजा थाली", "गुड़ की भेली", "रवा 1.25 किलो", "चावल 1.25 किलो", "साड़ियां - ब्लाउज पीस",
                            "मिठाई", "नारियल", "पाकीट", "चौरंग", "स्वागत सामग्री", "शरबत", "चांदी गिलास", "मिठाई कतली 32 पीस",
                            "बिछायत", "गलीचा", "ड्राय फ्रूट्स", "आइसक्रीम", "पानी बोतल 200 मिली", "ड्राय फ्रूट्स पैकिंग",
                            "चौरंग 2, पाटा 2 आसन सहित", "ढोली", "फोटोग्राफर", "सफेद पेपर, लाल पेन, पेड",
                            "चावल व कुंकुम के लिए कटोरी",
                        )),
                    TDuty("मायरा व्यवस्था (वर पक्ष)", "Mayra arrangements (groom's side)", family = 1,
                        items = listOf("पूजा थाली", "चौरंग", "पाटा आसन सहित", "गादी / बिछायत", "शरबत", "पानी बोतल",
                            "ढोली", "फोटोग्राफर", "माइक व साउंड")),
                ),
            ),
            TEvent(
                "कार्निवल (स्टॉल, गेम्स)", "Carnival (stalls, games)", day = 0, time = "10:30",
                duties = listOf(
                    TDuty("स्टॉल व गेम्स लगवाना", "Set up stalls and games",
                        items = listOf("स्टॉल", "गेम्स का सामान", "गेम्स के गिफ्ट", "साउंड सिस्टम", "एंकर", "पानी")),
                ),
            ),
            TEvent(
                "निकासी", "Nikasi", day = 0, time = "15:00",
                duties = listOf(
                    TDuty("निकासी व्यवस्था", "Nikasi arrangements", family = 1,
                        items = listOf("चना दाल भिगोना (घोड़ी के लिए)", "साफा बंधवाना", "घोड़ी", "बैंड",
                            "मखनिया लस्सी", "बादाम गुलकंद केसर कटोरी", "पानी बोतल", "टिश्यू पेपर")),
                    TDuty("श्री गणेश मंदिर व्यवस्था", "Ganesh mandir arrangements",
                        items = listOf("पानी", "नारियल पानी", "पेय पदार्थ", "सौंफ सुपारी")),
                ),
            ),
            TEvent(
                "बारात स्वागत एवं सामेला", "Baraat welcome and Samela", day = 0, time = "16:00",
                duties = listOf(
                    TDuty("बारात स्वागत एवं सामेला व्यवस्था", "Baraat welcome and Samela", family = 0,
                        items = listOf("स्वागत गुलाब पुष्प", "वेट टिश्यू पेपर", "पंडितजी", "फोटोग्राफर", "चौरंग",
                            "गलीचा", "पूजा थाली", "हार", "बुके", "स्प्रे", "कच्चा दूध", "नैपकिन")),
                    TDuty("मोबाइल सर्विस", "Mobile service (snacks)", family = 0,
                        items = listOf("काजू", "किशमिश", "बादाम", "कीवी", "खजूर", "फालूदा", "सौंफ सुपारी", "पानी बोतल")),
                ),
            ),
            TEvent(
                "स्वागत समारोह", "Reception", day = 0, time = "19:00",
                duties = listOf(
                    TDuty("बैठाकर भोजन व्यवस्था", "Seated dinner service",
                        items = listOf("25-30 लोगों की बैठक", "टेबल-कुर्सी", "पानी बोतल", "नैपकिन", "वरमाला")),
                ),
            ),
            TEvent(
                "तोरण", "Toran", day = 0, time = "18:00",
                duties = listOf(
                    TDuty("तोरण व्यवस्था", "Toran arrangements", family = 0,
                        items = listOf("पूजा की थाली", "तोरण", "मोली", "पाकीट", "नीम की डाली", "तलवार", "काजल", "कंघा",
                            "कांच", "मेहंदी", "चांदी का सिक्का", "दही", "खाजा", "चना दाल भिगोकर", "चौरंग", "कलश", "इंडोणी")),
                ),
            ),
            TEvent(
                "पाणिग्रहण संस्कार", "Panigrahan (phere)", day = 0, time = "23:00",
                duties = listOf(
                    TDuty("पाणिग्रहण व्यवस्था", "Panigrahan arrangements",
                        items = listOf("पूजा सामग्री", "हवनकुंड", "हवन सामग्री")),
                ),
            ),
        ),
    )

    val simpleWedding = Template(
        id = "simple_wedding",
        hi = "सामान्य विवाह",
        en = "Wedding (general)",
        descHi = "सगाई, हल्दी, मेहंदी, संगीत, बारात, फेरे, विदाई, रिसेप्शन",
        descEn = "Engagement, haldi, mehendi, sangeet, baraat, phere, vidaai, reception",
        familiesHi = listOf("वधू पक्ष", "वर पक्ष"),
        familiesEn = listOf("Bride's side", "Groom's side"),
        vendors = weddingVendors,
        events = listOf(
            TEvent("सगाई", "Engagement", day = -3, time = "18:00", duties = listOf(
                TDuty("अंगूठी व थाल", "Rings and thaal", items = listOf("अंगूठी", "थाल", "मिठाई", "नारियल", "फल")),
                TDuty("मेहमान स्वागत", "Welcome guests", items = listOf("कुंकुम तिलक", "गुलाब पुष्प", "पानी बोतल")),
            )),
            TEvent("हल्दी", "Haldi", day = -2, time = "10:00", duties = listOf(
                TDuty("हल्दी सामग्री", "Haldi items", items = listOf("हल्दी", "बेसन", "दही", "गुलाब जल", "कटोरी", "पीला कपड़ा")),
            )),
            TEvent("मेहंदी", "Mehendi", day = -2, time = "16:00", duties = listOf(
                TDuty("मेहंदी वाली व बैठक", "Mehendi artists and seating", items = listOf("मेहंदी कोन", "गादी व चादर", "पानी", "ढोल")),
            )),
            TEvent("संगीत", "Sangeet", day = -1, time = "19:00", duties = listOf(
                TDuty("साउंड, DJ व स्टेज", "Sound, DJ and stage", items = listOf("साउंड सिस्टम", "स्टेज", "लाइट", "एंकर")),
                TDuty("भोजन व्यवस्था", "Dinner"),
            )),
            TEvent("बारात", "Baraat", day = 0, time = "17:00", duties = listOf(
                TDuty("घोड़ी, बैंड व साफा", "Ghodi, band and safa", family = 1,
                    items = listOf("घोड़ी", "बैंड", "साफे", "चना दाल (घोड़ी के लिए)")),
                TDuty("बारात स्वागत", "Baraat welcome", family = 0, items = listOf("हार", "गुलाब पुष्प", "पानी बोतल", "आरती थाली")),
            )),
            TEvent("फेरे", "Phere", day = 0, time = "22:00", duties = listOf(
                TDuty("मंडप व पूजा सामग्री", "Mandap and puja items", items = listOf("हवन सामग्री", "हवनकुंड", "घी", "चावल", "कलश", "आम के पत्ते")),
            )),
            TEvent("विदाई", "Vidaai", day = 1, time = "06:00", duties = listOf(
                TDuty("विदाई की गाड़ी व सामान", "Vidaai car and luggage", family = 0,
                    items = listOf("सजी हुई गाड़ी", "नारियल", "चावल", "सामान की सूची")),
            )),
            TEvent("रिसेप्शन", "Reception", day = 2, time = "19:30", duties = listOf(
                TDuty("स्टेज व स्वागत", "Stage and welcome", items = listOf("स्टेज", "बुके", "गिफ्ट टेबल", "फोटोग्राफर")),
                TDuty("भोजन व्यवस्था", "Dinner"),
            )),
        ),
    )

    val grihaPravesh = Template(
        id = "griha_pravesh",
        hi = "गृह प्रवेश",
        en = "Griha pravesh",
        descHi = "पूजा, हवन और भोजन",
        descEn = "Puja, havan and lunch",
        vendors = listOf("पंडितजी" to "Pandit-ji", "हलवाई एवं केटरर्स" to "Halwai and caterers", "टेंट" to "Tent"),
        events = listOf(
            TEvent("गृह प्रवेश पूजा", "Griha pravesh puja", day = 0, time = "08:00", duties = listOf(
                TDuty("पूजा सामग्री", "Puja items", items = listOf("कलश", "नारियल", "आम के पत्ते", "हवन सामग्री", "घी", "फूल", "मिठाई")),
                TDuty("पंडितजी को लाना", "Bring pandit-ji"),
            )),
            TEvent("भोजन", "Lunch", day = 0, time = "12:30", duties = listOf(
                TDuty("भोजन व्यवस्था", "Lunch arrangements"),
                TDuty("मेहमान स्वागत", "Welcome guests", items = listOf("कुंकुम तिलक", "पानी बोतल")),
            )),
        ),
    )

    val satyanarayan = Template(
        id = "satyanarayan",
        hi = "सत्यनारायण कथा",
        en = "Satyanarayan katha",
        descHi = "कथा, आरती और प्रसाद",
        descEn = "Katha, aarti and prasad",
        vendors = listOf("पंडितजी" to "Pandit-ji"),
        events = listOf(
            TEvent("सत्यनारायण कथा", "Satyanarayan katha", day = 0, time = "18:00", duties = listOf(
                TDuty("पूजा सामग्री", "Puja items", items = listOf("केले के पत्ते", "पंचामृत", "तुलसी", "फूल", "दीपक", "कपूर")),
                TDuty("प्रसाद (शीरा)", "Prasad (sheera)", items = listOf("रवा", "घी", "शक्कर", "केला", "दूध")),
            )),
        ),
    )

    val blank = Template("blank", "खाली प्लान", "Blank plan", "खुद से कार्यक्रम जोड़ें", "Add your own events", emptyList())

    val all = listOf(marwariWedding, simpleWedding, grihaPravesh, satyanarayan, blank)

    /** Every event from every template, for "Add event from list". */
    val eventLibrary: List<TEvent> = all.flatMap { it.events }.filter { !it.general }.distinctBy { it.hi }

    fun name(t: Template, lang: String) = if (lang == "en") t.en else t.hi
    fun desc(t: Template, lang: String) = if (lang == "en") t.descEn else t.descHi
    fun name(e: TEvent, lang: String) = if (lang == "en") e.en else e.hi

    fun buildEvent(te: TEvent, mainDate: LocalDate, lang: String, families: List<String>, now: Long): Event {
        val eventDay = mainDate.plusDays(te.day.toLong())
        return Event(
            id = Ids.new(),
            name = if (lang == "en") te.en else te.hi,
            date = Dates.fmt(eventDay),
            time = te.time,
            general = te.general,
            updatedAt = now,
            duties = te.duties.map { td ->
                val from = td.dayFrom?.let { mainDate.plusDays(it.toLong()) } ?: eventDay
                val to = td.dayTo?.let { mainDate.plusDays(it.toLong()) }
                Duty(
                    id = Ids.new(),
                    title = if (lang == "en") td.en else td.hi,
                    date = Dates.fmt(from),
                    endDate = to?.let { Dates.fmt(it) } ?: "",
                    time = td.time,
                    items = td.items,
                    family = families.getOrNull(td.family) ?: "",
                    updatedAt = now,
                )
            },
        )
    }

    fun apply(t: Template, occasionName: String, mainDate: LocalDate, lang: String, now: Long): Occasion {
        val families = if (lang == "en") t.familiesEn else t.familiesHi
        return Occasion(
            id = Ids.new(),
            name = occasionName,
            families = families,
            updatedAt = now,
            events = t.events.map { buildEvent(it, mainDate, lang, families, now) },
            vendors = t.vendors.map { (hi, en) -> Vendor(Ids.new(), if (lang == "en") en else hi, updatedAt = now) },
        )
    }
}
