package com.utkarshkabra.mangalsarthi.i18n

/* Text for the stops of a yatra: a city with its dates, one room for each yatri at every stop. */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

val Strings.stopCity: String get() = pick("City / stop", "शहर / पड़ाव", "शहर / मुक्काम")
val Strings.stopCityHelp: String
    get() = pick(
        "Hotels in the same city on the same dates are one stop: a yatri gets one room there. In another city they get another room.",
        "एक ही शहर और तारीख के होटल एक पड़ाव हैं: वहाँ यात्री को एक ही कमरा मिलेगा। दूसरे शहर में अलग कमरा मिलेगा।",
        "एकाच शहरातील, एकाच तारखांची हॉटेल्स एक मुक्काम: तिथे यात्रीला एकच खोली. दुसऱ्या शहरात वेगळी खोली.",
    )
val Strings.stopFirstNight: String get() = pick("First night", "पहली रात", "पहिली रात्र")
val Strings.stopLeaveDay: String get() = pick("Leaving day", "निकलने का दिन", "निघण्याचा दिवस")
val Strings.stopFromRides: String get() = pick("Dates from the trains and buses (tap one):", "सफ़र से तारीखें (एक चुनें):", "प्रवासातून तारखा (एक निवडा):")
fun Strings.stopGapChip(place: String, dates: String): String = pick("$place · $dates", "$place · $dates", "$place · $dates")
val Strings.stopDatesAuto: String
    get() = pick("Dates filled from the trains and buses. Change them if needed.", "तारीखें सफ़र से भरी गईं। ज़रूरत हो तो बदल दें।", "तारखा प्रवासातून भरल्या. हवे तर बदला.")
val Strings.stopClearDates: String get() = pick("Clear dates", "तारीखें हटाएँ", "तारखा काढा")
val Strings.stopNoCity: String get() = pick("Other places", "बाकी जगहें", "इतर ठिकाणे")
fun Strings.stopWaiting(n: Int): String = pick("$n without a room", "$n बिना कमरे", "$n खोलीशिवाय")
val Strings.stopAllPlaced: String get() = pick("Everyone has a room", "सबको कमरा मिल गया", "सर्वांना खोली मिळाली")
fun Strings.stopPlaced(placed: Int, total: Int): String = pick("$placed of $total have a room", "$total में से $placed को कमरा", "$total पैकी $placed जणांना खोली")

val Strings.sameRooms: String get() = pick("Same rooms as last stop", "पिछले पड़ाव जैसे कमरे", "मागील मुक्कामासारख्या खोल्या")
fun Strings.sameRoomsHelp(from: String): String = pick(
    "People who shared a room at $from go into one room together here, in room-number order. Check the list, then fix the few that are different.",
    "$from में जो लोग एक कमरे में थे, वे यहाँ भी एक कमरे में रहेंगे, कमरा नंबर के क्रम से। सूची देख लें, जो अलग हों उन्हें बाद में बदल दें।",
    "$from येथे जे एका खोलीत होते ते इथेही एका खोलीत, खोली क्रमांकाच्या क्रमाने. यादी पाहा, वेगळे असतील ते नंतर बदला.",
)
fun Strings.sameRoomsFrom(from: String): String = pick("Copy from: $from", "किस पड़ाव से: $from", "कोणत्या मुक्कामावरून: $from")
fun Strings.sameRoomsWill(n: Int): String = pick("$n will get a room", "$n को कमरा मिलेगा", "$n जणांना खोली मिळेल")
val Strings.sameRoomsNone: String
    get() = pick("Nobody to copy: everyone already has a room here, or there is no space.", "कॉपी करने को कोई नहीं: सबको यहाँ कमरा मिल चुका है या जगह नहीं है।", "कॉपी करायला कोणी नाही: सर्वांना इथे खोली आहे किंवा जागा नाही.")
val Strings.sameRoomsGo: String get() = pick("Give these rooms", "ये कमरे दें", "या खोल्या द्या")
fun Strings.sameRoomsLeft(n: Int): String = pick("$n still without a room here (use auto-fill)", "$n को यहाँ अभी भी कमरा नहीं (अपने आप भरें से दें)", "$n जणांना इथे अजून खोली नाही (आपोआप भरा वापरा)")

val Strings.staysTitle: String get() = pick("Where they stay", "कहाँ ठहरेंगे", "कुठे राहणार")
fun Strings.noRoomAt(stop: String): String = pick("No room yet at $stop", "$stop में अभी कमरा नहीं", "$stop येथे अजून खोली नाही")
fun Strings.waitingAt(stop: String): String = pick("Without a room · $stop", "बिना कमरे · $stop", "खोलीशिवाय · $stop")
val Strings.removeFromThisStop: String get() = pick("Remove from this room", "इस कमरे से हटाएँ", "या खोलीतून काढा")
val Strings.roomStillNeeded: String get() = pick("Room still needed", "कमरा बाकी", "खोली बाकी")
fun Strings.roomStillNeededChip(n: Int): String = pick("Room needed $n", "कमरा बाकी $n", "खोली बाकी $n")
fun Strings.missingRoomsLine(people: Int, waiting: Int): String = pick(
    "$people people · $waiting still need a room somewhere",
    "$people लोग · $waiting को किसी पड़ाव पर कमरा बाकी",
    "$people लोक · $waiting जणांना कुठेतरी खोली बाकी",
)
fun Strings.addsRoom(room: String): String = pick("Give $room too", "$room भी दें", "$room पण द्या")
val Strings.addsRoomHelp: String
    get() = pick("This is a different stop: their other rooms stay as they are.", "यह दूसरा पड़ाव है: उनके बाकी कमरे जैसे हैं वैसे रहेंगे।", "हा वेगळा मुक्काम आहे: त्यांच्या इतर खोल्या तशाच राहतील.")
fun Strings.stayAtLine(stop: String, place: String, room: String): String = pick("$stop: $place · $room", "$stop: $place · $room", "$stop: $place · $room")
val Strings.stopsLabel: String get() = pick("Stops", "पड़ाव", "मुक्काम")

val Strings.karyakartaHeading: String get() = pick("Karyakartas", "कार्यकर्ता", "कार्यकर्ते")
val Strings.yatrisHeading: String get() = pick("Yatris", "यात्री", "यात्री")
val Strings.inThisRoom: String get() = pick("Already in this room", "इसी कमरे में है", "याच खोलीत आहे")
val Strings.noRoomShort: String get() = pick("No room", "बिना कमरे", "खोलीशिवाय")
fun Strings.chooseRoomAt(stop: String): String = pick("Choose a room · $stop", "कमरा चुनें · $stop", "खोली निवडा · $stop")
