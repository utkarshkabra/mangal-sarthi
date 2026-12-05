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
    val notes: String = "",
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

    /*
     * Ladki / ladke ki shaadi: Marwari / Maheshwari programme lists with samagri, from the family's printed lists.
     * Times and days are only a starting point; the organiser sets the real ones.
     */
    private fun items(s: String) = s.split(',').map { it.trim() }.filter { it.isNotEmpty() }

    private val mungHath = TEvent(
        "मूंग हाथ", "Mung haath", day = -8, time = "07:00",
        duties = listOf(TDuty("मूंग बिखेरना", "Mung bikherna",
            items = items("मूंग, मांगलिक, कुंकुम, चावल, मोली, थालियां, दरियां, मांगलिक बटी 250 ग्राम की, पेय पदार्थ"))),
    )

    private val kunkumChhantna = TEvent(
        "कुंकुम छांटणा", "Kunkum chhantna", day = -8, time = "11:00",
        duties = listOf(TDuty("कुंकुम छांटणा सामग्री", "Kunkum chhantna items",
            items = items(
                "मांगलिक, कुंकुम, चावल, मोली, अगरबत्ती, पूजा सुपारी 11, मूंग, नारियल, पीला चावल, पिसी हुई हल्दी, " +
                    "घी का दीपक, रूई, घी, माचिस, साबुत धनिया, पीला चावल के लिए सफेद वस्त्र, पेड, बालपेन, " +
                    "विवाह की पत्रिका, छांटणा का पाना, चौरंग 1, पाटा 2, लालटेन गोला, आसन 2, दरियां बिछाने की, " +
                    "आटे का सातफल, लाल वस्त्र, गोटो, गलीचा 1, ऋतुफल, पान पत्ता 21, फूलमाला 1, पुष्प छुट्टा, दूब, बर्फ, " +
                    "लोटा 2, थाली 4, कलश, बाटकी 4+4, पानी कंटर, ट्रे"
            ),
            notes = "महाराज, नाई और ढोली को कहना")),
    )

    private val ghritpan = TEvent(
        "घृतपान", "Ghritpan", day = -1, time = "06:30",
        duties = listOf(TDuty("घृतपान सामग्री", "Ghritpan items",
            items = items("मांगलिक, कुंकुम, चावल, मोली, घी, पतासा, कटोरी, चौरंग, मिट्टी का कलश, काली मिर्च"))),
    )

    private val vinayak = TEvent(
        "विनायकजी स्थापना", "Vinayak-ji sthapana", day = -1, time = "07:15",
        duties = listOf(TDuty("विनायकजी सामग्री", "Vinayak-ji items",
            items = items(
                "मांगलिक, कुंकुम, मोली, चावल 1 किलो, घी, रूई, माचिस, काकन डोरा, राखियां, नारियल 2, राई, नमक, मूंग, " +
                    "साबुत धनिया, खोपरा वाटी 3, पापड़, हल्दी गांठ, खाजा, गेहूं 1 किलो, तणी के लिए दीया बड़ा 1, छोटा दीया, " +
                    "पूजा सुपारी 41, जनेऊ जोड़ा, लाल वस्त्र, सफेद वस्त्र, साबुत बादाम 31, पीठी, मेहंदी, लापसी, नेतो, " +
                    "चांदी की चूड़ी, पिसी हुई हल्दी, गुलाल, सिंदूर, अगरबत्ती, दीपक 5, पीली सरसों, तांबे का कलश, " +
                    "पंच मेवा 250 ग्राम, खारक 31, पतासा, लौंग, इलायची, प्रसाद पेड़ा ½ किलो, तणी के लिए छड़ा, पाटा 2, " +
                    "छुट्टा रुपया, थाली 2, बाटकी 8, कलश 2, ऋतुफल 7, पान पत्ता 31, पुष्प, दूब, मांगलिक बटी 250 ग्राम की"
            ),
            notes = "कुम्हार को विनायक के लिए बुलाना। महाराज और ढोली को कहना, नाई को छड़ा के लिए कहना।")),
    )

    private val sangeet = TEvent(
        "संगीत संध्या", "Sangeet sandhya", day = -1, time = "19:00",
        duties = listOf(TDuty("संगीत संध्या व्यवस्था", "Sangeet arrangements",
            items = items("स्टेज व्यवस्था, सोफा/कुर्सी बींदराजा की, माइक, लाइटिंग, टेप रिकॉर्डर + टेप"))),
    )

    private val chak = TEvent(
        "चाक मूंगधणा", "Chak mungdhana", day = -1, time = "09:30",
        duties = listOf(TDuty("चाक मूंगधणा सामग्री", "Chak mungdhana items",
            items = items(
                "पूजा की थाली, कुम्हार को 2 सीधा निकालना, चाक ओढ़ाने के लिए पीस, कलश में डालने के लिए लिफाफा, " +
                    "लेडीज के लिए माला, कलश के लिए माला, मांगलिक बटी 500 ग्राम, मेहंदी मोली पैकिंग"
            ))),
    )

    private val battisi = TEvent(
        "बत्तीसी", "Battisi", day = -5, time = "11:00",
        duties = listOf(TDuty("बत्तीसी सामग्री", "Battisi items",
            items = items("रवा का धामा, गुड़ की भेली, 32 रुपया, भाई और बाकी को देने के लिए लिफाफा, भाभियों को साड़ियां, नारियल"))),
    )

    private val mayra = TEvent(
        "मायरा", "Mayra", day = -1, time = "15:00",
        duties = listOf(
            TDuty("सामालेणा सामग्री", "Samalena items",
                items = items(
                    "पूजा की थाली, शरबत का लोटा (लाल वस्त्र से बांधकर), नेतो, चांदी की हंसली, भाभी की साड़ी, " +
                        "बाकी के लिए ब्लाउज पीस, रोकड़ का लिफाफा, चांदी का गिलास, सफेद पाना, लाल बालपेन, पेड, " +
                        "चौरंग 2, चौरंग पर आसन 2"
                )),
            TDuty("मायरा व्यवस्था", "Mayra arrangements",
                items = items("मांगलिक, पूजा की थाली, बिछायत, चौरंग, बाटकियां, थाली 4, पेय पदार्थ, पानी")),
        ),
    )

    private val guestRooms = TEvent(
        "मेहमानों के ठहरने की व्यवस्था", "Guest stay", day = -2, general = true,
        duties = listOf(TDuty("मेहमानों के कमरों की सामग्री", "Guest room items", dayFrom = -2,
            items = items(
                "तेल, कांच, कंघी, नहाने का साबुन, कपड़े का साबुन, हाथ धोने का साबुन, दंतमंजन, टूथपेस्ट, ताला, " +
                    "शैम्पू पाउच, पाउडर, क्रीम, ताश, नैपकिन"
            ))),
    )

    val ladkiWedding = Template(
        id = "ladki_wedding",
        hi = "लड़की की शादी (वधू पक्ष)",
        en = "Daughter's wedding (bride's side)",
        descHi = "मूंग हाथ, कुंकुम छांटणा, घृतपान, विनायकजी, संगीत, चाक, मायरा, सामेला, तोरण, फेरा, पेरावणी — पूरी सामग्री के साथ",
        descEn = "Mung haath to peravani, with the full samagri for each programme",
        familiesHi = listOf("वधू पक्ष", "वर पक्ष"),
        familiesEn = listOf("Bride's side", "Groom's side"),
        vendors = weddingVendors,
        events = listOf(
            mungHath, kunkumChhantna, battisi, ghritpan, vinayak, chak, mayra, sangeet,
            TEvent(
                "सामेला", "Samela", day = 0, time = "10:00",
                duties = listOf(TDuty("सामेला सामग्री", "Samela items",
                    items = items(
                        "पूजा की थाली, तांबे की परात, दूध, श्रीफल, नैपकिन, बींदराजा के कपड़े, हार व पुष्पगुच्छ, " +
                            "नगदी रुपया, खोल का सामान, ठंडाई का सामान, हरियाली (दूर्वा)"
                    ),
                    notes = "बरना में ब्याही मिलनी होती है।")),
            ),
            TEvent(
                "तोरण", "Toran", day = 0, time = "11:00",
                duties = listOf(TDuty("तोरण सामग्री", "Toran items",
                    items = items(
                        "तोरण, तलवार, नीम की डाली, मिट्टी का कलश, पूजा की थाली, थाली के रोकड़ रुपये, कांच, काजल की डिब्बी, " +
                            "घोड़ी का कपड़ा, कंघा, छड़ (चांदी की चूड़ी), नेतो बांधा हुआ दही, कुंकुम, चावल, मांगलिक, मोली, मेहंदी"
                    ),
                    notes = "चने की दाल सुबह ही भिगो दें।")),
            ),
            TEvent(
                "फेरा (चंवरी)", "Phera (chanwari)", day = 0, time = "22:00",
                duties = listOf(TDuty("फेरे की सामग्री", "Phera items",
                    items = items(
                        "श्रीफल 5, गेहूं 1 किलो, लाल वस्त्र, तांबे का लोटा, मांगलिक, चावल 2 किलो, सफेद वस्त्र, भगोना, " +
                            "सुपारी 51, थांब, खूंटियां, कच्चा सूत, हवन पुड़ा, बादाम 31, मूंग, धनिया, सूपड़ा, लाई, कपूर, रूई, " +
                            "खारक 21, अगरबत्ती, शुद्ध घी 1 किलो, कच्चा दूध, मोली, हल्दी, काली मिट्टी, गोबर, गौमूत्र, " +
                            "मगद का लड्डू, मेहंदी, सिंदूर, ईंटें 5-7, हरियाली पान, खाजा 11, पाटा, खोपरा गिट, पत्तल, दोना, " +
                            "पंचामृत, सरवा, लौंग, इलायची, छाणा, तिल व जौ, पताशा, खेजड़ी का पत्ता, पीपल की समिधा, पीली राई, " +
                            "आम व बड़ की समिधा, रंगोली"
                    ))),
            ),
            TEvent(
                "पेरावणी", "Peravani", day = 1, time = "06:00",
                duties = listOf(TDuty("पेरावणी सामग्री", "Peravani items",
                    items = items(
                        "दूल्हे के कपड़े, दुल्हन को ओढ़ाने की साड़ी, चौरंग, शॉल, श्रीफल, खसेल में मिठाई, रुपये का हार, " +
                            "मेकअप सामान, पीला की साड़ी, पेचा, बाहुली, पेहरावणी के बेस, रंग, छापा की थाली"
                    ),
                    notes = "पेरावणी के बाद भट्टी का दस्तूर, राणी का दस्तूर व मांडा बरसावे।")),
            ),
            guestRooms,
        ),
    )

    val ladkaWedding = Template(
        id = "ladka_wedding",
        hi = "लड़के की शादी (वर पक्ष)",
        en = "Son's wedding (groom's side)",
        descHi = "मूंग हाथ, घोड़ी बन्ना, बत्तीसी, विनायकजी, तिलक, संगीत, चाक, मायरा, निकासी, सामेला, बारात का सामान — पूरी सामग्री के साथ",
        descEn = "Mung haath to nikasi and samela, with the full samagri and what to take in the baraat",
        familiesHi = listOf("वर पक्ष", "वधू पक्ष"),
        familiesEn = listOf("Groom's side", "Bride's side"),
        vendors = weddingVendors,
        events = listOf(
            mungHath, kunkumChhantna, battisi,
            TEvent(
                "घोड़ी बन्ना", "Ghodi banna", day = -2, time = "16:00",
                duties = listOf(TDuty("घोड़ी बन्ना व्यवस्था", "Ghodi banna arrangements",
                    items = items("दरियां, बिछाने के लिए सफेद चादर (संभव हो तो), पानी कंटर, गिलास, पानी केन"))),
            ),
            TEvent(
                "तिलक + साड़ी प्रोग्राम", "Tilak and saree programme", day = -2, time = "11:00",
                duties = listOf(TDuty("तिलक + साड़ी सामग्री", "Tilak and saree items",
                    items = items(
                        "देवी-देवता की साड़ियां 14, वेश 1 (कुल 15), पेटीकोट पैकिंग, मेकअप सामान पैकिंग, " +
                            "ड्रेस का कपड़ा लेडीज 2 पीस, पैंट-शर्ट 1, लड़के या लड़की की ड्रेस 1, छोल का सामान, रोकड़ रुपया, " +
                            "मेहंदी मोली पैकिंग, पायजेब जोड़ी, सोने की रकम, तिलक के समय नैपकिन बड़े 2, चौरंग 2, आसन 2, " +
                            "गलीचा (भवन में बिछायत के लिए), देवी-देवता का तिलक छांटणा पाना, पूजा की थाली, दीपक, कांच का गोला, " +
                            "आटे का फल, कलश, फ्रूट पैकिंग, 5 किलो मिठाई (लड्डू), पुष्पहार बड़े 2, पुष्प गुच्छ 2, पुष्प छुट्टा, " +
                            "दूब, आइसक्रीम, पेपर नैपकिन"
                    ),
                    notes = "पंडितजी, नाई और ढोली को बुलाना")),
            ),
            ghritpan, vinayak, chak, mayra, sangeet,
            TEvent(
                "निकासी", "Nikasi", day = 0, time = "08:30",
                duties = listOf(
                    TDuty("निकासी सामग्री", "Nikasi items",
                        items = items(
                            "पूजा की थाली, घोड़ी के लिए भीगी दाल, घोड़ी का गहना, लिफाफे 101/- 51/- 21/-, पेय पदार्थ और उसका सामान, " +
                                "लगाम पकड़ाई के लिफाफे"
                        ),
                        notes = "निकासी के बाद दूल्हेराजा के ठहरने की व्यवस्था।"),
                    TDuty("बरी की पेटी (बारात में साथ)", "Bari ki peti (goes with the baraat)",
                        items = items(
                            "मांगलिक, 2.5 वेश, फेरफटा की साड़ी, सावन चप्पल, सोने की रकम, छींक, बिछुड़ा, पायजेब, सटको, " +
                                "चांदी की डिब्बी 4, चांदी की अंगूठी, मिश्री की सज्जा, तणी की साड़ी, चप्पल जोड़ी"
                        )),
                    TDuty("मांडा बरसाने का सामान (बारात में साथ)", "For manda barsana (goes with the baraat)",
                        items = items(
                            "छुट्टा रुपया चिल्लर, ड्राई फ्रूट, पताशा, फूल पताशा, छोल का सामान, सौंफ-सुपारी, सामेला के लिए स्प्रे, " +
                                "गिफ्ट पैकेट, सफेद पाना, लाल बालपेन"
                        )),
                    TDuty("बादरवाल (बारात में साथ)", "Badarwal (goes with the baraat)",
                        items = items("साड़ी हल्की-भारी 2, तनी ताई, टोपी, बीटी 1, साले की पेरावणी ड्रेस")),
                ),
            ),
            TEvent(
                "सामेला", "Samela", day = 0, time = "10:00",
                duties = listOf(TDuty("सामेला सामग्री", "Samela items",
                    items = items(
                        "पूजा की थाली, तांबे की परात, दूध, श्रीफल, नैपकिन, बींदराजा के कपड़े, हार व पुष्पगुच्छ, " +
                            "नगदी रुपया, खोल का सामान, ठंडाई का सामान"
                    ),
                    notes = "बरना में ब्याही मिलनी होती है।")),
            ),
            TEvent(
                "वधू का सामा (बहू स्वागत)", "Welcoming the bride (sama)", day = 1, time = "08:00",
                duties = listOf(TDuty("वधू सामा लेवे तब की सामग्री", "Items when the bride is welcomed",
                    items = items("कांसे की बाटकी, थालियां 6, खाजा, सुपारी, बादाम, खारक, थालियों के नीचे मांडणा, बार रुकाई पाकिट"))),
            ),
            guestRooms,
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

    val all = listOf(ladkiWedding, ladkaWedding, marwariWedding, simpleWedding, grihaPravesh, satyanarayan, blank)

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
                    notes = td.notes,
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
