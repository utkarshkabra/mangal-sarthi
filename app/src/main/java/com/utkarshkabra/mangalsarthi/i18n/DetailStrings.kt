package com.utkarshkabra.mangalsarthi.i18n

import com.utkarshkabra.mangalsarthi.share.YatriDetails

/* Text for the groups organisers make, and for sending yatris their details on WhatsApp. */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

// ----- groups -----
val Strings.groupsTitle: String get() = pick("Groups", "समूह", "गट")
val Strings.newGroup: String get() = pick("New group", "नया समूह", "नवा गट")
val Strings.groupName: String get() = pick("Group name", "समूह का नाम", "गटाचे नाव")
val Strings.groupsMine: String get() = pick("Your groups", "आपके समूह", "तुमचे गट")
val Strings.groupsNone: String
    get() = pick("No groups yet. Make one: write a name, then tick people.", "अभी कोई समूह नहीं। नया बनाएँ: नाम लिखें, फिर लोग चुनें।", "अजून गट नाहीत. नवा बनवा: नाव लिहा, मग लोक निवडा.")
fun Strings.groupPeople(n: Int): String = pick("$n yatris", "$n यात्री", "$n यात्री")
val Strings.groupChangePeople: String get() = pick("Add / remove people", "लोग जोड़ें / हटाएँ", "लोक जोडा / काढा")
val Strings.groupEmpty: String get() = pick("Nobody in this group yet.", "इस समूह में अभी कोई नहीं।", "या गटात अजून कोणी नाही.")
val Strings.groupTakeOut: String get() = pick("Take out", "समूह से हटाएँ", "गटातून काढा")
val Strings.groupKeepsPeople: String get() = pick("A yatri can be in more than one group.", "एक यात्री कई समूहों में हो सकता है।", "एक यात्री अनेक गटांत असू शकतो.")
val Strings.allGroupsFilter: String get() = pick("All groups", "सब समूह", "सर्व गट")
val Strings.allReferred: String get() = pick("Everyone", "सब", "सर्व")

// ----- sending -----
val Strings.sendDetails: String get() = pick("Send details", "जानकारी भेजें", "माहिती पाठवा")
val Strings.sendWhat: String get() = pick("What to send", "क्या-क्या भेजना है", "काय पाठवायचे")
fun Strings.detailPart(p: YatriDetails.Part): String = when (p) {
    YatriDetails.Part.RIDES -> pick("Train, bus, seat", "ट्रेन, बस, सीट", "ट्रेन, बस, सीट")
    YatriDetails.Part.STAY -> pick("Hotel, room", "होटल, कमरा", "हॉटेल, खोली")
    YatriDetails.Part.DUTY -> pick("Duties", "ड्यूटी", "ड्युटी")
    YatriDetails.Part.SEVA -> pick("Seva shifts", "सेवा पारी", "सेवा पाळी")
}
val Strings.sendHow: String get() = pick("How", "कैसे भेजें", "कसे पाठवायचे")
val Strings.sendOneMessage: String get() = pick("One message for all", "सबकी एक साथ", "सर्वांची एकत्र")
val Strings.sendEachOwn: String get() = pick("Each their own", "हर व्यक्ति को उसकी", "प्रत्येकाला त्याची")
val Strings.sendWithMobiles: String get() = pick("Show mobile numbers", "मोबाइल नंबर भी दिखाएँ", "मोबाईल नंबरही दाखवा")
fun Strings.sendFamily(names: String): String = pick("Also for others on this mobile: $names", "इसी मोबाइल वाले भी: $names", "याच मोबाईलवरील इतरही: $names")
val Strings.sendPreview: String get() = pick("The message", "मैसेज", "मेसेज")
val Strings.sendOnWhatsApp: String get() = pick("Send on WhatsApp", "WhatsApp पर भेजें", "WhatsApp वर पाठवा")
fun Strings.sendPart(i: Int, n: Int): String = pick("Send part $i of $n", "भाग $i / $n भेजें", "भाग $i / $n पाठवा")
fun Strings.sendPartTitle(i: Int, n: Int): String = pick("(part $i of $n)", "(भाग $i / $n)", "(भाग $i / $n)")
val Strings.sendEachHelp: String
    get() = pick("WhatsApp opens one chat at a time: tap each name, then Send there.", "WhatsApp एक बार में एक ही चैट खोलता है: हर नाम पर टैप करें, फिर वहाँ भेजें दबाएँ।", "WhatsApp एका वेळी एकच चॅट उघडते: प्रत्येक नावावर टॅप करा, मग तिथे पाठवा दाबा.")
fun Strings.sendOpened(n: Int, all: Int): String = pick("$n of $all opened", "$all में से $n खोले", "$all पैकी $n उघडले")
fun Strings.sendNoMobile(names: String): String = pick("No mobile: $names", "मोबाइल नहीं: $names", "मोबाईल नाही: $names")
fun Strings.sendRoomMissing(n: Int, names: String): String = pick("$n still need a room somewhere: $names", "$n को किसी पड़ाव पर कमरा बाकी: $names", "$n जणांना कुठेतरी खोली बाकी: $names")
val Strings.sendNothing: String get() = pick("Nothing to send: tick something above.", "भेजने को कुछ नहीं: ऊपर कुछ चुनें।", "पाठवायला काही नाही: वर काही निवडा.")

// ----- inside the message -----
fun Strings.detailHello(name: String, occ: String): String =
    pick("🙏 Namaste $name,\nyour details for *$occ*:", "🙏 नमस्ते $name,\n*$occ* की आपकी जानकारी:", "🙏 नमस्कार $name,\n*$occ* ची तुमची माहिती:")
fun Strings.detailHelloFamily(name: String, occ: String): String =
    pick("🙏 Namaste $name and family,\nyour details for *$occ*:", "🙏 नमस्ते $name एवं परिवार,\n*$occ* की आपकी जानकारी:", "🙏 नमस्कार $name आणि परिवार,\n*$occ* ची तुमची माहिती:")
val Strings.detailRides: String get() = pick("Travel", "सफ़र", "प्रवास")
val Strings.detailStay: String get() = pick("Stay", "ठहरना", "मुक्काम")
val Strings.detailDuty: String get() = pick("Duty", "ड्यूटी", "ड्युटी")
val Strings.detailSeva: String get() = pick("Seva shifts", "सेवा पारी", "सेवा पाळी")
fun Strings.detailGroup(names: String): String = pick("Group: *$names*", "समूह: *$names*", "गट: *$names*")
fun Strings.detailUnder(name: String): String = pick("under the name $name", "$name के नाम से", "$name या नावाने")
fun Strings.sendTurnMissing(n: Int, names: String): String = pick("$n have no seva shift in the plan: $names", "$n की सेवा पारी (पाठ) अभी नहीं लगी: $names", "$n जणांची सेवा पाळी (पाठ) अजून लावलेली नाही: $names")
fun Strings.detailSeat(seat: String): String = pick("Seat: *$seat*", "सीट: *$seat*", "सीट: *$seat*")
fun Strings.detailAsk(who: String): String = pick("Any question: $who", "कुछ पूछना हो तो: $who", "काही विचारायचे असल्यास: $who")
