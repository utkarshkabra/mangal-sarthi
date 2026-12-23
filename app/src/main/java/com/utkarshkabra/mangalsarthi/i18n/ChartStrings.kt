package com.utkarshkabra.mangalsarthi.i18n

import com.utkarshkabra.mangalsarthi.data.Ticket

/* Text for train charts, seats, coach lists, the yatri page and the kurta list. */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

// ---------- reading charts ----------
val Strings.chartsTitle: String get() = pick("Charts and lists", "चार्ट और सूचियाँ", "चार्ट आणि याद्या")
val Strings.chartsFill: String get() = pick("Fill from charts (PDF, Excel)", "चार्ट से भरें (PDF, Excel)", "चार्टमधून भरा (PDF, Excel)")
val Strings.chartsHelp: String
    get() = pick(
        "Choose the train charts, the yatra Excel or the kurta list: one file or several. You see what was found first; nothing is added until you press Add.",
        "ट्रेन चार्ट, यात्रा की Excel या कुर्ता सूची चुनें — एक या कई फ़ाइलें। पहले जो मिला वह दिखेगा; \"जोड़ें\" दबाने तक कुछ नहीं जुड़ता।",
        "ट्रेन चार्ट, यात्रेची Excel किंवा कुर्ता यादी निवडा — एक किंवा अनेक फाइल्स. आधी जे सापडले ते दिसेल; \"जोडा\" दाबेपर्यंत काही जोडले जात नाही.",
    )
val Strings.chartsPick: String get() = pick("Choose files", "फ़ाइलें चुनें", "फाइल्स निवडा")
val Strings.chartsNothing: String get() = pick("No train chart or kurta list found in these files.", "इन फ़ाइलों में कोई ट्रेन चार्ट या कुर्ता सूची नहीं मिली।", "या फाइल्समध्ये ट्रेन चार्ट किंवा कुर्ता यादी सापडली नाही.")
fun Strings.trainTable(train: String, n: Int): String = pick("Train $train · $n names", "ट्रेन $train · $n नाम", "ट्रेन $train · $n नावे")
fun Strings.fromSheet(name: String): String = pick("From: $name", "कहाँ से: $name", "कोठून: $name")
fun Strings.rideGoesTo(name: String): String = pick("Ride: $name", "सफ़र: $name", "प्रवास: $name")
fun Strings.rideWillBeMade(train: String): String = pick("A new ride will be made: $train", "नया सफ़र बनेगा: $train", "नवा प्रवास बनेल: $train")
fun Strings.kurtaTable(n: Int, sized: Int): String = pick("Kurta list · $n names · $sized with size", "कुर्ता सूची · $n नाम · $sized का साइज़", "कुर्ता यादी · $n नावे · $sized चा साइज")
fun Strings.matchedLine(found: Int, fresh: Int): String = pick("$found found in the plan · $fresh new", "$found योजना में मिले · $fresh नए", "$found योजनेत सापडले · $fresh नवे")
val Strings.similarTitle: String get() = pick("Same person, spelling differs", "वही व्यक्ति, स्पेलिंग अलग", "तीच व्यक्ती, स्पेलिंग वेगळे")
val Strings.newYatrisTitle: String get() = pick("New yatris", "नए यात्री", "नवे यात्री")
fun Strings.seatsLine(fresh: Int, changed: Int): String = pick("Seats: $fresh new · $changed change", "सीटें: $fresh नई · $changed बदलेंगी", "सीट: $fresh नव्या · $changed बदलतील")
fun Strings.renamedLine(n: Int): String = pick("$n names will be spelled as on the list", "$n नाम सूची जैसे लिखे जाएँगे", "$n नावे यादीप्रमाणे लिहिली जातील")
val Strings.latestToggle: String
    get() = pick(
        "These lists are correct and the latest (names, numbers, mobiles and seats as on them)",
        "ये सूचियाँ सही और सबसे नई हैं (नाम, नंबर, मोबाइल और सीट इन्हीं जैसे होंगे)",
        "या याद्या बरोबर आणि नवीन आहेत (नावे, नंबर, मोबाइल आणि सीट यांच्याप्रमाणे)",
    )
fun Strings.notOnListTitle(n: Int): String = pick("$n yatris in the plan are not on these lists", "योजना के $n यात्री इन सूचियों में नहीं हैं", "योजनेतील $n यात्री या याद्यांत नाहीत")
val Strings.removeThem: String get() = pick("Remove them from the plan", "इन्हें योजना से हटाएँ", "यांना योजनेतून काढा")
fun Strings.chartsDone(added: Int, updated: Int, seats: Int): String =
    pick("$added new · $updated updated · $seats seats", "$added नए · $updated अपडेट · $seats सीटें", "$added नवे · $updated अपडेट · $seats सीट")
val Strings.showAll: String get() = pick("Show all", "सब देखें", "सर्व पहा")

// ---------- seats ----------
fun Strings.placeName(p: String): String = when (p.uppercase()) {
    "KHANDWA" -> pick("Khandwa", "खंडवा", "खंडवा")
    "OMKARESHWAR" -> pick("Omkareshwar", "ओंकारेश्वर", "ओंकारेश्वर")
    "UJJAIN" -> pick("Ujjain", "उज्जैन", "उज्जैन")
    "JALGAON" -> pick("Jalgaon", "जलगाँव", "जळगाव")
    else -> p
}

/** One line for a seat: "S5-44 LO", "RAC 12", "वेटिंग 3", "बस से". */
fun Strings.ticketText(t: Ticket): String = when (t.status) {
    Ticket.SEAT -> listOf(listOf(t.coach, t.berth).filter { it.isNotBlank() }.joinToString("-"), t.type).filter { it.isNotBlank() }.joinToString(" ")
        .ifBlank { pick("Seat to come", "सीट बाकी", "सीट बाकी") }
    Ticket.RAC -> "RAC ${t.note}".trim()
    Ticket.WL -> pick("Waiting ${t.note}", "वेटिंग ${t.note}", "वेटिंग ${t.note}").trim()
    Ticket.CNF -> pick("Confirmed, seat to come", "कन्फ़र्म, सीट बाकी", "कन्फर्म, सीट बाकी")
    Ticket.NA -> pick("Seat details to come", "सीट विवरण बाकी", "सीट तपशील बाकी") + (if (t.note.isNotBlank()) " · " + placeName(t.note) else "")
    Ticket.OWN -> pick("Joins on own", "खुद जुड़ेंगे", "स्वतः येतील") + (if (t.note.isNotBlank()) " · " + placeName(t.note) else "")
    Ticket.BUS -> pick("By bus", "बस से", "बसने")
    Ticket.NO -> pick("Not on this ride", "इस सफ़र में साथ नहीं", "या प्रवासात नाहीत")
    else -> t.status
}

fun Strings.statusName(status: String): String = when (status) {
    Ticket.SEAT -> pick("Seat", "सीट", "सीट")
    Ticket.RAC -> "RAC"
    Ticket.WL -> pick("Waiting", "वेटिंग", "वेटिंग")
    Ticket.CNF -> pick("Confirmed", "कन्फ़र्म", "कन्फर्म")
    Ticket.NA -> pick("Details to come", "विवरण बाकी", "तपशील बाकी")
    Ticket.OWN -> pick("Joins on own", "खुद जुड़ेंगे", "स्वतः येतील")
    Ticket.BUS -> pick("By bus", "बस से", "बसने")
    Ticket.NO -> pick("Not coming", "साथ नहीं", "सोबत नाहीत")
    else -> status
}

/** The heading of a group on the coach list. */
fun Strings.groupTitle(coach: String, status: String, note: String): String = when {
    coach.isNotBlank() -> pick("Coach $coach", "कोच $coach", "कोच $coach")
    status == Ticket.CNF -> pick("Confirmed, seat to come", "कन्फ़र्म, सीट बाकी", "कन्फर्म, सीट बाकी")
    status == Ticket.NA -> pick("Seat details to come", "सीट विवरण बाकी", "सीट तपशील बाकी")
    status == Ticket.OWN -> pick("Join directly", "सीधे जुड़ेंगे", "थेट येतील") + if (note.isNotBlank()) ": " + placeName(note) else ""
    else -> statusName(status)
}

val Strings.coachList: String get() = pick("Coach list", "कोच सूची", "कोच यादी")
fun Strings.onRideLine(onRide: Int, seated: Int): String = pick("$onRide on this ride · $seated with seats", "इस सफ़र में $onRide · $seated की सीट", "या प्रवासात $onRide · $seated ची सीट")
val Strings.coachLeader: String get() = pick("Coach leader", "कोच लीडर", "कोच लीडर")
val Strings.chooseLeader: String get() = pick("Choose leader", "लीडर चुनें", "लीडर निवडा")
val Strings.noLeaderYet: String get() = pick("No leader yet", "अभी कोई लीडर नहीं", "अजून लीडर नाही")
val Strings.clearLeader: String get() = pick("No leader", "कोई लीडर नहीं", "लीडर नाही")
val Strings.shareCoachList: String get() = pick("Send coach list", "कोच सूची भेजें", "कोच यादी पाठवा")
val Strings.noTicketsYet: String
    get() = pick(
        "No seats on this ride yet. Fill them from the train chart (PDF or Excel).",
        "इस सफ़र की अभी कोई सीट नहीं। ट्रेन चार्ट (PDF या Excel) से भरें।",
        "या प्रवासाच्या अजून सीट नाहीत. ट्रेन चार्ट (PDF किंवा Excel) मधून भरा.",
    )

// ---------- one yatri ----------
fun Strings.memberNo(n: Int): String = "#$n"
val Strings.genderMale: String get() = pick("Male", "पुरुष", "पुरुष")
val Strings.genderFemale: String get() = pick("Female", "महिला", "महिला")
fun Strings.ageYears(n: Int): String = pick("$n yrs", "$n वर्ष", "$n वर्षे")
val Strings.throughLabel: String get() = pick("Group (through)", "समूह (किसके द्वारा)", "गट (कोणामार्फत)")
val Strings.seatsTitle: String get() = pick("Seats", "सीटें", "सीट")
val Strings.noTicket: String get() = pick("No ticket", "टिकट नहीं", "तिकीट नाही")
val Strings.editSeat: String get() = pick("Seat", "सीट", "सीट")
val Strings.coachLabel: String get() = pick("Coach", "कोच", "कोच")
val Strings.berthLabel: String get() = pick("Berth", "बर्थ", "बर्थ")
val Strings.berthType: String get() = pick("Berth type", "बर्थ प्रकार", "बर्थ प्रकार")
val Strings.statusLabel2: String get() = pick("Status", "स्थिति", "स्थिती")
val Strings.selfBooked: String get() = pick("Booked it themselves", "खुद बुक किया", "स्वतः बुक केले")
val Strings.pnrLabel: String get() = "PNR"
val Strings.numberOrPlace: String get() = pick("Number or place", "नंबर या जगह", "नंबर किंवा ठिकाण")
val Strings.clearTicket: String get() = pick("Remove seat", "सीट हटाएँ", "सीट काढा")
val Strings.editYatri: String get() = pick("Edit details", "विवरण बदलें", "तपशील बदला")
val Strings.memberNoLabel: String get() = pick("Member no. (S N)", "सदस्य नंबर (S N)", "सदस्य नंबर (S N)")
val Strings.ageLabel: String get() = pick("Age", "उम्र", "वय")
val Strings.nameLabel: String get() = pick("Name", "नाम", "नाव")
val Strings.roomTitle: String get() = pick("Room", "कमरा", "खोली")
val Strings.allGroups: String get() = pick("All groups", "सब समूह", "सर्व गट")
val Strings.openYatri: String get() = pick("Open", "खोलें", "उघडा")

// ---------- kurta ----------
val Strings.kurtaTitle: String get() = pick("Kurta", "कुर्ता", "कुर्ता")
val Strings.kurtaListTitle: String get() = pick("Kurta list", "कुर्ता सूची", "कुर्ता यादी")
val Strings.kurtaSize: String get() = pick("Size", "साइज़", "साइज")
val Strings.kurtaGiven: String get() = pick("Given", "दे दिया", "दिला")
val Strings.kurtaNoSize: String get() = pick("Size to come", "साइज़ बाकी", "साइज बाकी")
val Strings.notOnKurtaList: String get() = pick("Not on the kurta list", "कुर्ता सूची में नहीं", "कुर्ता यादीत नाही")
val Strings.addToKurtaList: String get() = pick("Add to kurta list", "कुर्ता सूची में जोड़ें", "कुर्ता यादीत जोडा")
val Strings.removeFromKurtaList: String get() = pick("Take off kurta list", "कुर्ता सूची से हटाएँ", "कुर्ता यादीतून काढा")
fun Strings.kurtaSummary(n: Int, sized: Int, given: Int): String =
    pick("$n on the list · $sized sizes · $given given", "सूची में $n · $sized के साइज़ · $given को दिया", "यादीत $n · $sized चे साइज · $given ना दिला")
val Strings.filterNoSize: String get() = pick("No size", "साइज़ बाकी", "साइज बाकी")
val Strings.filterNotGiven: String get() = pick("Not given", "नहीं दिया", "दिला नाही")
val Strings.shareKurtaList: String get() = pick("Send kurta list", "कुर्ता सूची भेजें", "कुर्ता यादी पाठवा")

// ---------- Aadhaar: only the last 4 digits are kept ----------
val Strings.aadhaarLabel: String get() = pick("Aadhaar: last 4 digits", "आधार: अंतिम 4 अंक", "आधार: शेवटचे 4 अंक")
val Strings.aadhaarHelp: String
    get() = pick(
        "Only the last 4 digits are kept, to match the ID card. Never the full number.",
        "ID से मिलाने के लिए सिर्फ़ अंतिम 4 अंक रखे जाते हैं, पूरा नंबर कभी नहीं।",
        "ओळखपत्राशी जुळवण्यासाठी फक्त शेवटचे 4 अंक ठेवले जातात, पूर्ण नंबर कधीच नाही.",
    )
fun Strings.aadhaarShown(last4: String): String = pick("Aadhaar XXXX XXXX $last4", "आधार XXXX XXXX $last4", "आधार XXXX XXXX $last4")
