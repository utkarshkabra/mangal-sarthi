package com.utkarshkabra.mangalsarthi.i18n

/* Text for adding guests from a list (paste, Excel, PDF, photo), the template, swapping rooms and filling rooms. */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

// ----- Starting an import -----

val Strings.importList: String get() = pick("Add from a list", "सूची से जोड़ें", "यादीतून जोडा")
val Strings.importListHelp: String
    get() = pick(
        "Already have the list? Add everyone at once from Excel, PDF, a photo or a WhatsApp message.",
        "सूची पहले से बनी है? Excel, PDF, फ़ोटो या WhatsApp मैसेज से सबको एक साथ जोड़ें।",
        "यादी आधीच तयार आहे? Excel, PDF, फोटो किंवा WhatsApp मेसेजमधून सर्वांना एकदम जोडा.",
    )
val Strings.pickFile: String get() = pick("Choose a file", "फ़ाइल चुनें", "फाइल निवडा")
val Strings.pickFileHelp: String get() = pick("Excel, PDF, CSV or a photo of the list", "Excel, PDF, CSV या सूची की फ़ोटो", "Excel, PDF, CSV किंवा यादीचा फोटो")
val Strings.pasteGuestList: String get() = pick("Or paste the list here", "या सूची यहाँ चिपकाएँ", "किंवा यादी इथे पेस्ट करा")
val Strings.pasteHint: String
    get() = pick(
        "101  Ramesh Sharma  98xxxxxxxx  (4)\n102  Sunita Gupta  97xxxxxxxx",
        "101  रमेश शर्मा  98xxxxxxxx  (4)\n102  सुनीता गुप्ता  97xxxxxxxx",
        "101  रमेश शर्मा  98xxxxxxxx  (4)\n102  सुनीता गुप्ता  97xxxxxxxx",
    )
val Strings.readList: String get() = pick("Read the list", "सूची पढ़ें", "यादी वाचा")
val Strings.readingList: String get() = pick("Reading the list…", "सूची पढ़ी जा रही है…", "यादी वाचत आहे…")
val Strings.importPrivacy: String
    get() = pick(
        "The list is read on this phone. It is not sent anywhere.",
        "सूची इसी फ़ोन पर पढ़ी जाती है, कहीं भेजी नहीं जाती।",
        "यादी याच फोनवर वाचली जाते, कुठेही पाठवली जात नाही.",
    )
val Strings.whatWorks: String
    get() = pick(
        "Works with: columns like No. / Name / Room / Mobile, or lines like \"101 Ramesh 98xxxxxxxx (4)\". A heading above the columns (a building's name) becomes a new place.",
        "चलेगा: No. / नाम / कमरा / मोबाइल जैसे कॉलम, या \"101 रमेश 98xxxxxxxx (4)\" जैसी लाइनें। कॉलम के ऊपर लिखा नाम (जैसे बिल्डिंग का नाम) नई जगह बनेगा।",
        "चालेल: No. / नाव / खोली / मोबाईल असे कॉलम, किंवा \"101 रमेश 98xxxxxxxx (4)\" अशा ओळी. कॉलमच्या वर लिहिलेले नाव (इमारतीचे नाव) नवीन ठिकाण होईल.",
    )

// ----- Template -----

val Strings.sendTemplate: String get() = pick("Send the template", "टेम्पलेट भेजें", "टेम्पलेट पाठवा")
val Strings.templateHelp: String
    get() = pick(
        "An Excel sheet with the right columns, for whoever is making the list. Fill it and add it here.",
        "सही कॉलम वाली Excel शीट, जो सूची बना रहा है उसे भेजें। भरकर यहाँ जोड़ दें।",
        "योग्य कॉलम असलेली Excel शीट, जो यादी बनवत आहे त्याला पाठवा. भरून इथे जोडा.",
    )
val Strings.templateFileName: String get() = pick("Guest list template", "मेहमान सूची टेम्पलेट", "पाहुणे यादी टेम्पलेट")
val Strings.templateSheet: String get() = pick("Guests", "मेहमान", "पाहुणे")

// ----- Problems -----

val Strings.importOldExcel: String
    get() = pick(
        "This is an old Excel file (.xls). Open it in Excel and save as .xlsx, or save it as PDF.",
        "यह पुरानी Excel फ़ाइल (.xls) है। Excel में खोलकर .xlsx या PDF में सेव करें।",
        "ही जुनी Excel फाइल (.xls) आहे. Excel मध्ये उघडून .xlsx किंवा PDF मध्ये सेव्ह करा.",
    )
val Strings.importUnknownType: String
    get() = pick("This kind of file can't be read. Use Excel, PDF, CSV or a photo.", "यह फ़ाइल पढ़ी नहीं जा सकती। Excel, PDF, CSV या फ़ोटो चुनें।", "ही फाइल वाचता येत नाही. Excel, PDF, CSV किंवा फोटो निवडा.")
val Strings.importReaderNotReady: String
    get() = pick(
        "The photo reader is still downloading on this phone. Connect to the internet and try again in a minute.",
        "फ़ोटो पढ़ने वाला हिस्सा अभी फ़ोन पर डाउनलोड हो रहा है। इंटरनेट चालू रखकर एक मिनट बाद फिर कोशिश करें।",
        "फोटो वाचणारा भाग अजून फोनवर डाउनलोड होत आहे. इंटरनेट चालू ठेवून एका मिनिटाने पुन्हा प्रयत्न करा.",
    )
val Strings.importNothing: String
    get() = pick("No names were found in this list.", "इस सूची में कोई नाम नहीं मिला।", "या यादीत एकही नाव सापडले नाही.")
val Strings.importFailed: String
    get() = pick("The file could not be read. Try a PDF or a clearer photo, or paste the list.", "फ़ाइल पढ़ी नहीं जा सकी। PDF या साफ़ फ़ोटो चुनें, या सूची चिपकाएँ।", "फाइल वाचता आली नाही. PDF किंवा स्पष्ट फोटो निवडा, किंवा यादी पेस्ट करा.")
val Strings.photoCheck: String
    get() = pick(
        "Read from a picture: please check names and numbers before adding.",
        "फ़ोटो से पढ़ा गया है: जोड़ने से पहले नाम और नंबर एक बार देख लें।",
        "फोटोवरून वाचले आहे: जोडण्यापूर्वी नावे आणि नंबर एकदा तपासा.",
    )

// ----- Checking the list -----

val Strings.checkList: String get() = pick("Check before adding", "जोड़ने से पहले देख लें", "जोडण्यापूर्वी तपासा")
fun Strings.foundSummary(guests: Int, rooms: Int, places: Int): String =
    pick("$guests guests · $rooms rooms · $places places", "$guests मेहमान · $rooms कमरे · $places जगह", "$guests पाहुणे · $rooms खोल्या · $places ठिकाणे")
fun Strings.notUnderstood(n: Int): String =
    pick(if (n == 1) "1 line not understood" else "$n lines not understood", "$n लाइनें समझ नहीं आईं", "$n ओळी समजल्या नाहीत")
val Strings.addAsGuest: String get() = pick("Add as guest", "मेहमान बनाएं", "पाहुणा म्हणून जोडा")
fun Strings.placeNumber(n: Int): String = pick("Place $n", "जगह $n", "ठिकाण $n")
val Strings.putInto: String get() = pick("Put these rooms in", "ये कमरे किस जगह में डालें", "या खोल्या कोणत्या ठिकाणी")
val Strings.newPlaceNamed: String get() = pick("New place", "नई जगह", "नवीन ठिकाण")
val Strings.namePlaceFirst: String get() = pick("Write the place's name", "जगह का नाम लिखें", "ठिकाणाचे नाव लिहा")
val Strings.newRoomTag: String get() = pick("new room", "नया कमरा", "नवीन खोली")
val Strings.noRoomGroup: String get() = pick("No room yet (choose later)", "अभी कमरा नहीं (बाद में चुनें)", "अजून खोली नाही (नंतर निवडा)")
val Strings.alreadyThere: String get() = pick("already added", "पहले से है", "आधीच आहे")
fun Strings.alreadyRoom(room: String): String = pick("already in $room", "पहले से $room में", "आधीच $room मध्ये")
fun Strings.addImported(n: Int): String = pick(if (n == 1) "Add 1 guest" else "Add $n guests", "$n मेहमान जोड़ें", "$n पाहुणे जोडा")
fun Strings.importedDone(guests: Int, rooms: Int): String =
    pick("Added $guests guests and $rooms new rooms", "$guests मेहमान और $rooms नए कमरे जोड़े गए", "$guests पाहुणे आणि $rooms नवीन खोल्या जोडल्या")
val Strings.selectAll: String get() = pick("All", "सभी", "सर्व")
val Strings.editRow: String get() = pick("Change", "बदलें", "बदला")
val Strings.roomField: String get() = pick("Room (leave empty to choose later)", "कमरा (खाली छोड़ें तो बाद में चुनें)", "खोली (रिकामी ठेवल्यास नंतर निवडा)")
val Strings.startOver: String get() = pick("Another list", "दूसरी सूची", "दुसरी यादी")

// ----- Contacts -----

val Strings.manyContacts: String get() = pick("Choose many contacts", "कई संपर्क एक साथ चुनें", "अनेक संपर्क एकदम निवडा")

// ----- Moving and swapping -----

fun Strings.moveTo(room: String): String = pick("Move to $room", "$room में भेजें", "$room मध्ये पाठवा")
fun Strings.swapWith(name: String): String = pick("Swap with $name", "$name से अदला-बदली", "$name शी अदलाबदल")
val Strings.swapHelp: String
    get() = pick(
        "Move them, or swap places with someone already in that room.",
        "सिर्फ़ भेज दें, या उस कमरे में किसी से जगह बदल लें।",
        "फक्त पाठवा, किंवा त्या खोलीतील कोणाशी जागा बदला.",
    )
fun Strings.roomWillBe(n: Int, cap: Int): String = pick("That room will have $n / $cap", "उस कमरे में $n / $cap हो जाएंगे", "त्या खोलीत $n / $cap होतील")

// ----- Filling rooms -----

val Strings.autoFill: String get() = pick("Fill rooms automatically", "कमरे अपने आप भरें", "खोल्या आपोआप भरा")
val Strings.autoFillHelp: String
    get() = pick(
        "Guests without a room are put into rooms with space, in list order. You can change any room later.",
        "बिना कमरे वाले मेहमान, सूची के क्रम में, खाली जगह वाले कमरों में रखे जाएंगे। बाद में कोई भी कमरा बदल सकते हैं।",
        "खोली नसलेले पाहुणे, यादीच्या क्रमाने, जागा असलेल्या खोल्यांत ठेवले जातील. नंतर कोणतीही खोली बदलू शकता.",
    )
val Strings.allPlaces: String get() = pick("All places", "सभी जगह", "सर्व ठिकाणे")
fun Strings.willFill(n: Int): String = pick(if (n == 1) "1 guest gets a room" else "$n guests get a room", "$n मेहमानों को कमरा मिलेगा", "$n पाहुण्यांना खोली मिळेल")
fun Strings.noSpaceFor(n: Int): String = pick("No space for $n", "$n के लिए जगह नहीं", "$n साठी जागा नाही")
val Strings.fillNow: String get() = pick("Fill", "भरें", "भरा")
val Strings.noFreeRooms: String get() = pick("No room has space.", "किसी कमरे में जगह नहीं है।", "कोणत्याही खोलीत जागा नाही.")
