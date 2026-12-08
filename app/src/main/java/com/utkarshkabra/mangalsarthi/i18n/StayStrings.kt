package com.utkarshkabra.mangalsarthi.i18n

/* Text for where guests stay: places, rooms, guests, the waiting list, messages and the room slips PDF. */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

val Strings.tabArrange: String get() = pick("Arrangements", "व्यवस्था", "व्यवस्था")
val Strings.partStay: String get() = pick("Stay", "ठहरना", "मुक्काम")
val Strings.partVendors: String get() = pick("Vendors", "वेंडर", "वेंडर")

// ----- Overview -----

val Strings.stayTotal: String get() = pick("Guests staying", "कुल ठहराव", "एकूण मुक्काम")
fun Strings.staySummary(places: Int, rooms: Int): String = pick("$places places · $rooms rooms", "$places जगह · $rooms कमरे", "$places ठिकाणे · $rooms खोल्या")
fun Strings.ofPeople(cap: Int): String = pick("/ $cap people", "/ $cap लोग", "/ $cap लोक")
fun Strings.spacesFree(n: Int): String = pick("$n places free", "$n जगह खाली", "$n जागा रिकाम्या")
fun Strings.roomsWithSpace(n: Int): String = pick("$n with space", "$n कमरों में जगह", "$n खोल्यांत जागा")
fun Strings.roomsFull(n: Int): String = pick("$n full", "$n भरे", "$n भरल्या")
fun Strings.roomsOver(n: Int): String = pick("$n over-full", "$n ज़्यादा भरे", "$n जास्त भरल्या")
fun Strings.unplaced(n: Int): String =
    pick(if (n == 1) "1 guest has no room yet" else "$n guests have no room yet", "$n मेहमानों को अभी कमरा नहीं मिला", "$n पाहुण्यांना अजून खोली नाही")
val Strings.searchGuests: String get() = pick("Find a guest: who is staying where?", "मेहमान खोजें: कौन कहाँ ठहरा है?", "पाहुणा शोधा: कोण कुठे राहतो?")
val Strings.noStays: String
    get() = pick(
        "No places yet. Add a hotel, a dharamshala or a relative's house, then its rooms.",
        "अभी कोई जगह नहीं जोड़ी। होटल, धर्मशाला या किसी के घर को जोड़ें, फिर उसके कमरे।",
        "अजून कोणतेही ठिकाण नाही. हॉटेल, धर्मशाळा किंवा नातेवाईकांचे घर जोडा, मग खोल्या.",
    )
val Strings.legendSpace: String get() = pick("Space", "जगह है", "जागा आहे")
val Strings.legendFull: String get() = pick("Full", "भरा", "भरली")
val Strings.legendOver: String get() = pick("Over-full", "ज़्यादा भरा", "जास्त भरली")
val Strings.legendEmpty: String get() = pick("Empty", "खाली", "रिकामी")
fun Strings.roomsCount(n: Int): String = pick(if (n == 1) "1 room" else "$n rooms", "$n कमरे", "$n खोल्या")

// ----- A place -----

val Strings.addPlace: String get() = pick("Add a place", "जगह जोड़ें", "ठिकाण जोडा")
val Strings.editPlace: String get() = pick("Edit place", "जगह बदलें", "ठिकाण बदला")
val Strings.placeName: String get() = pick("Name (hotel, dharamshala, house)", "नाम (होटल, धर्मशाला, घर)", "नाव (हॉटेल, धर्मशाळा, घर)")
val Strings.placeAddress: String get() = pick("Address", "पता", "पत्ता")
val Strings.inchargeName: String get() = pick("In-charge (who looks after guests there)", "प्रभारी (वहाँ देखने वाले)", "प्रभारी (तिथे पाहणारे)")
val Strings.inchargeMobile: String get() = pick("In-charge's mobile", "प्रभारी का मोबाइल", "प्रभारींचा मोबाईल")
val Strings.inchargeShort: String get() = pick("In-charge", "प्रभारी", "प्रभारी")
val Strings.filterSpace: String get() = pick("Space", "जगह है", "जागा आहे")
val Strings.filterFull: String get() = pick("Full", "भरे", "भरल्या")
val Strings.filterOver: String get() = pick("Over-full", "ज़्यादा", "जास्त")
val Strings.noRooms: String get() = pick("No rooms yet. Add them below.", "अभी कोई कमरा नहीं। नीचे से जोड़ें।", "अजून खोली नाही. खाली जोडा.")
val Strings.addRoom: String get() = pick("Add a room", "कमरा जोड़ें", "खोली जोडा")
val Strings.addManyRooms: String get() = pick("Add many rooms at once", "एक साथ कई कमरे जोड़ें", "एकदम अनेक खोल्या जोडा")
val Strings.firstRoom: String get() = pick("First room", "पहला कमरा", "पहिली खोली")
val Strings.lastRoom: String get() = pick("Last room", "आखिरी कमरा", "शेवटची खोली")
val Strings.perRoom: String get() = pick("People per room", "हर कमरे में लोग", "प्रत्येक खोलीत लोक")
fun Strings.addNRooms(n: Int, a: Int, b: Int): String = pick("Add $n rooms ($a–$b)", "$n कमरे जोड़ें ($a–$b)", "$n खोल्या जोडा ($a–$b)")
val Strings.roomName: String get() = pick("Room number or name", "कमरा नंबर या नाम", "खोली नंबर किंवा नाव")
fun Strings.roomLabel(name: String, numberLike: Boolean): String =
    if (!numberLike) name else pick("Room $name", "कमरा $name", "खोली $name")
val Strings.sendListToIncharge: String get() = pick("Send list to in-charge", "सूची प्रभारी को भेजें", "यादी प्रभारींना पाठवा")
val Strings.sendList: String get() = pick("Send the list", "सूची भेजें", "यादी पाठवा")

// ----- A room -----

val Strings.howManyFit: String get() = pick("How many people can stay", "कितने लोग रह सकते हैं", "किती लोक राहू शकतात")
fun Strings.overBy(n: Int): String = pick(
    "$n more than fit. Get a mattress or move someone to another room.",
    "$n व्यक्ति ज़्यादा है। गद्दा मंगवाएं या किसी को दूसरे कमरे में भेजें।",
    "$n जण जास्त आहेत. गादी मागवा किंवा कोणाला दुसऱ्या खोलीत पाठवा.",
)
fun Strings.spaceLeft(n: Int): String = pick("Space for $n more", "$n की जगह खाली", "$n जणांची जागा रिकामी")
val Strings.roomDetails: String get() = pick("Room details", "कमरे की जानकारी", "खोलीची माहिती")
val Strings.ifYouLike: String get() = pick("(optional)", "(चाहें तो)", "(हवे असल्यास)")
val Strings.roomFeatures: List<String>
    get() = when (code) {
        "hi" -> listOf("AC", "कूलर", "अटैच बाथरूम", "गीज़र", "नीचे वाला")
        "mr" -> listOf("AC", "कूलर", "अटॅच बाथरूम", "गीझर", "खालचा")
        else -> listOf("AC", "Cooler", "Attached bath", "Geyser", "Ground floor")
    }
val Strings.beds: String get() = pick("Beds", "पलंग", "पलंग")
val Strings.mattresses: String get() = pick("Mattresses", "गद्दे", "गाद्या")
val Strings.floor: String get() = pick("Floor", "मंज़िल", "मजला")
fun Strings.stayingHere(families: Int, people: Int): String =
    pick("Staying here · $families families, $people people", "यहाँ ठहरने वाले · $families परिवार, $people लोग", "येथे राहणारे · $families कुटुंबे, $people लोक")
val Strings.addGuest: String get() = pick("Add guest", "मेहमान जोड़ें", "पाहुणा जोडा")
fun Strings.peopleN(n: Int): String = pick(if (n == 1) "1 person" else "$n people", if (n == 1) "1 व्यक्ति" else "$n लोग", if (n == 1) "1 व्यक्ती" else "$n लोक")
fun Strings.fromPlace(x: String): String = pick("from $x", "$x से", "$x हून")
fun Strings.arriveOn(d: String): String = pick("arrives $d", "आएंगे $d", "येतील $d")
fun Strings.leaveOn(d: String): String = pick("leaves $d", "जाएंगे $d", "जातील $d")
val Strings.changeRoom: String get() = pick("Change room", "कमरा बदलें", "खोली बदला")
val Strings.arrivedTick: String get() = pick("Arrived", "पहुँच गए", "पोहोचले")
val Strings.backToWaiting: String get() = pick("Remove from room", "कमरे से हटाएं", "खोलीतून काढा")
val Strings.sendRoomToAll: String get() = pick("Send room to all", "सबको कमरा नंबर भेजें", "सर्वांना खोली नंबर पाठवा")
val Strings.thisRoomSlip: String get() = pick("This room's slip", "इस कमरे की पर्ची", "या खोलीची चिठ्ठी")
val Strings.editGuest: String get() = pick("Edit guest", "मेहमान बदलें", "पाहुणा बदला")

// ----- Adding guests -----

fun Strings.addToRoom(room: String): String = pick("Add guests to $room", "$room में मेहमान जोड़ें", "$room मध्ये पाहुणे जोडा")
fun Strings.tabWaiting(n: Int): String = pick("No room · $n", "बिना कमरे · $n", "खोली नाही · $n")
val Strings.tabFromPeople: String get() = pick("People list", "लोग सूची", "लोक यादी")
val Strings.fromPhoneContacts: String get() = pick("From phone contacts", "फ़ोन संपर्क से", "फोन संपर्कातून")
val Strings.orTypeName: String get() = pick("or write a new name", "या नया नाम लिखें", "किंवा नवीन नाव लिहा")
val Strings.guestName: String get() = pick("Name", "नाम", "नाव")
val Strings.howMany: String get() = pick("How many people", "कितने लोग", "किती लोक")
val Strings.moreInfo: String get() = pick("More (optional): from where, dates", "और जानकारी (चाहें तो): कहाँ से, तारीख", "अधिक माहिती (हवी तर): कुठून, तारीख")
val Strings.fromWhere: String get() = pick("Coming from", "कहाँ से आ रहे हैं", "कुठून येत आहेत")
val Strings.arriveDate: String get() = pick("Arrival date", "आने की तारीख", "येण्याची तारीख")
val Strings.leaveDate: String get() = pick("Leaving date", "जाने की तारीख", "जाण्याची तारीख")
fun Strings.addNGuests(n: Int): String = pick(if (n == 1) "Add 1 guest" else "Add $n guests", "$n मेहमान जोड़ें", "$n पाहुणे जोडा")
val Strings.addWaitingGuest: String get() = pick("Write a guest (room later)", "मेहमान लिखें (कमरा बाद में)", "पाहुणा लिहा (खोली नंतर)")
val Strings.noneWaiting: String get() = pick("Everyone has a room.", "सबको कमरा मिल गया है।", "सर्वांना खोली मिळाली आहे.")
val Strings.inPeopleList: String get() = pick("from People list", "लोग सूची से", "लोक यादीतून")

// ----- Guests and waiting list -----

val Strings.guestsTitle: String get() = pick("Guests", "मेहमान", "पाहुणे")
val Strings.waitingTitle: String get() = pick("Guests without a room", "बिना कमरे वाले मेहमान", "खोली नसलेले पाहुणे")
fun Strings.familiesPeople(f: Int, p: Int): String = pick("$f families · $p people", "$f परिवार · $p लोग", "$f कुटुंबे · $p लोक")
val Strings.waitingHelp: String
    get() = pick("Write names first and give rooms later.", "पहले नाम लिख लें, कमरा बाद में दें।", "आधी नावे लिहा, खोली नंतर द्या.")
val Strings.giveRoom: String get() = pick("Give room", "कमरा दें", "खोली द्या")
val Strings.chooseRoom: String get() = pick("Choose a room", "कमरा चुनें", "खोली निवडा")
fun Strings.foundN(n: Int): String = pick("$n found", "$n मिले", "$n सापडले")
val Strings.notFound: String get() = pick("No guest by that name.", "इस नाम का कोई मेहमान नहीं।", "या नावाचा पाहुणा नाही.")
val Strings.allGuests: String get() = pick("All guests", "सभी मेहमान", "सर्व पाहुणे")

// ----- WhatsApp messages -----

fun Strings.guestRoomMessage(name: String, occ: String, place: String, room: String, more: String): String = pick(
    "🙏 Namaste $name,\nYour stay for *$occ*:\n🏨 *$place*\n🚪 *$room*$more",
    "🙏 नमस्ते $name,\n*$occ* में आपके ठहरने की व्यवस्था:\n🏨 *$place*\n🚪 *$room*$more",
    "🙏 नमस्कार $name,\n*$occ* साठी तुमची राहण्याची व्यवस्था:\n🏨 *$place*\n🚪 *$room*$more",
)
fun Strings.inchargeLine(name: String, phone: String): String =
    pick("In-charge: $name $phone", "प्रभारी: $name $phone", "प्रभारी: $name $phone").trim()
fun Strings.placeListTitle(place: String, occ: String): String =
    pick("🏨 *$place* · who stays where\n$occ", "🏨 *$place* · कौन कहाँ ठहरा है\n$occ", "🏨 *$place* · कोण कुठे राहतो\n$occ")
val Strings.emptyRoom: String get() = pick("(empty)", "(खाली)", "(रिकामी)")

// ----- Room slips PDF -----

val Strings.slipsPdf: String get() = pick("Room slips", "कमरे की पर्चियाँ", "खोलीच्या चिठ्ठ्या")
val Strings.slipsHelp: String
    get() = pick(
        "A slip for each room with names and numbers, to cut and stick on the door",
        "हर कमरे की पर्ची: नाम व नंबर, काटकर दरवाज़े पर लगाएं",
        "प्रत्येक खोलीची चिठ्ठी: नावे व नंबर, कापून दारावर लावा",
    )
val Strings.slipsCut: String get() = pick("Cut along the dashed lines", "कटी लाइन से काटें", "तुटक रेषेवर कापा")
val Strings.colNo: String get() = pick("No.", "क्र.", "क्र.")
val Strings.noStaysForSlips: String get() = pick("Add places and rooms first.", "पहले जगह और कमरे जोड़ें।", "आधी ठिकाणे व खोल्या जोडा.")
