package com.utkarshkabra.mangalsarthi.i18n

/* Text for trains and buses, task status, stages, copying a yatra and the yatra pack. */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

// ----- Rides -----

val Strings.partJourney: String get() = pick("Travel", "सफ़र", "प्रवास")
val Strings.addRide: String get() = pick("Train or bus", "ट्रेन या बस", "ट्रेन किंवा बस")
val Strings.fillFromPack: String get() = pick("Fill from Excel", "Excel से भरें", "Excel मधून भरा")
val Strings.noRides: String get() = pick("No train or bus yet", "अभी कोई ट्रेन या बस नहीं", "अजून ट्रेन किंवा बस नाही")
val Strings.noRidesHelp: String
    get() = pick(
        "Add each train and bus with its stations. Stations with tea or food become duties with alarms.",
        "हर ट्रेन और बस उसके स्टेशनों के साथ जोड़ें। जहाँ चाय या खाना है, वह स्टेशन अलार्म के साथ काम बन जाता है।",
        "प्रत्येक ट्रेन आणि बस स्टेशनांसह जोडा. जिथे चहा किंवा जेवण आहे, ते स्टेशन अलार्मसह काम बनते.",
    )
val Strings.train: String get() = pick("Train", "ट्रेन", "ट्रेन")
val Strings.bus: String get() = pick("Bus", "बस", "बस")
val Strings.trainNumber: String get() = pick("Train number or bus name", "ट्रेन नंबर या बस का नाम", "ट्रेन नंबर किंवा बसचे नाव")
val Strings.rideName: String get() = pick("Name (optional)", "नाम (चाहें तो)", "नाव (हवे असल्यास)")
val Strings.firstDay: String get() = pick("Day it starts", "चलने का दिन", "सुटण्याचा दिवस")
val Strings.stations: String get() = pick("Stations", "स्टेशन", "स्टेशन")
val Strings.station: String get() = pick("Station", "स्टेशन", "स्टेशन")
val Strings.arrives: String get() = pick("Arrives", "पहुँचे", "पोहोचते")
val Strings.departs: String get() = pick("Leaves", "चले", "सुटते")
val Strings.foodHere: String get() = pick("Food here", "यहाँ खाना", "इथे जेवण")
val Strings.foodWords: List<String> get() = when (code) {
    "en" -> listOf("Tea", "Breakfast", "Lunch", "Dinner", "Milk", "Water")
    "mr" -> listOf("चहा", "नाश्ता", "जेवण", "रात्रीचे जेवण", "दूध", "पाणी")
    else -> listOf("चाय", "नाश्ता", "भोजन", "रात का खाना", "दूध", "पानी")
}
val Strings.addStation: String get() = pick("Add station", "स्टेशन जोड़ें", "स्टेशन जोडा")
val Strings.pasteChart: String get() = pick("Paste a time chart", "समय चार्ट चिपकाएँ", "वेळापत्रक चिकटवा")
val Strings.pasteChartHelp: String
    get() = pick(
        "Copy the rows from Excel or WhatsApp: station, arrival, departure, food. Each line becomes a station.",
        "Excel या WhatsApp से पंक्तियाँ कॉपी करें: स्टेशन, पहुँचे, चले, खाना। हर पंक्ति एक स्टेशन बनेगी।",
        "Excel किंवा WhatsApp मधून ओळी कॉपी करा: स्टेशन, पोहोचते, सुटते, जेवण. प्रत्येक ओळ एक स्टेशन बनेल.",
    )
val Strings.readChart: String get() = pick("Read stations", "स्टेशन पढ़ें", "स्टेशन वाचा")
fun Strings.readStations(n: Int): String = pick("$n stations read", "$n स्टेशन पढ़े", "$n स्टेशन वाचले")
val Strings.nothingRead: String get() = pick("No station with a time found", "समय के साथ कोई स्टेशन नहीं मिला", "वेळेसह स्टेशन सापडले नाही")
val Strings.saveRide: String get() = pick("Save", "सहेजें", "जतन करा")
val Strings.deleteRide: String get() = pick("Delete this ride", "यह सफ़र हटाएँ", "हा प्रवास काढा")
val Strings.onlyFood: String get() = pick("Food stops only", "सिर्फ़ खाने वाले", "फक्त जेवणाचे")
fun Strings.haltMin(n: Int): String = pick("stops $n min", "$n मिनट रुकेगी", "$n मिनिटे थांबेल")
fun Strings.foodStops(n: Int): String = pick("$n food stops", "$n खाने वाले स्टेशन", "$n जेवणाची स्टेशन")
fun Strings.dayN(n: Int): String = pick("Day $n", "दिन $n", "दिवस $n")
val Strings.noOneFood: String get() = pick("no one yet", "अभी कोई नहीं", "अजून कोणी नाही")
val Strings.openRide: String get() = pick("Open ride", "सफ़र देखें", "प्रवास पाहा")
val Strings.rideGone: String get() = pick("This ride was removed", "यह सफ़र हटा दिया गया", "हा प्रवास काढला")

// ----- Status and stages -----

val Strings.statusTodo: String get() = pick("To do", "बाकी", "बाकी")
val Strings.statusOk: String get() = pick("Done", "हो गया", "झाले")
val Strings.statusCheck: String get() = pick("To check", "देखना है", "तपासायचे")
val Strings.statusLabel: String get() = pick("Status", "स्थिति", "स्थिती")
val Strings.byStage: String get() = pick("By stage", "हिस्से से", "टप्प्यानुसार")

// ----- Copying -----

val Strings.copyStays: String get() = pick("Places and rooms (without guests)", "जगहें और कमरे (मेहमान नहीं)", "जागा आणि खोल्या (पाहुणे नाहीत)")

// ----- Yatra pack -----

val Strings.packTitle: String get() = pick("Fill from Excel", "Excel से यात्रा भरें", "Excel मधून यात्रा भरा")
val Strings.packHelp: String
    get() = pick(
        "One Excel file with sheets for rooms, trains and buses, work and contacts. Each sheet is known by its headings. Nothing is added until you press Add.",
        "एक Excel फ़ाइल जिसमें कमरे, ट्रेन-बस, काम और संपर्क की शीट हों। हर शीट उसके शीर्षकों से पहचानी जाती है। \"जोड़ें\" दबाने तक कुछ नहीं जुड़ता।",
        "एक Excel फाइल ज्यात खोल्या, ट्रेन-बस, काम आणि संपर्काची शीट असेल. प्रत्येक शीट तिच्या शीर्षकांवरून ओळखली जाते. \"जोडा\" दाबेपर्यंत काही जोडले जात नाही.",
    )
val Strings.packPick: String get() = pick("Choose Excel file", "Excel फ़ाइल चुनें", "Excel फाइल निवडा")
val Strings.packNothing: String
    get() = pick(
        "No rooms, rides, work or contacts found. Check that each sheet has a heading row.",
        "कमरे, सफ़र, काम या संपर्क नहीं मिले। देखें कि हर शीट में शीर्षक की पंक्ति हो।",
        "खोल्या, प्रवास, काम किंवा संपर्क सापडले नाहीत. प्रत्येक शीटमध्ये शीर्षकाची ओळ आहे का ते पाहा.",
    )
val Strings.packRooms: String get() = pick("Rooms", "कमरे", "खोल्या")
val Strings.packRides: String get() = pick("Trains and buses", "ट्रेन और बस", "ट्रेन आणि बस")
val Strings.packWork: String get() = pick("Work list", "काम की सूची", "कामांची यादी")
val Strings.packContacts: String get() = pick("Contacts", "संपर्क", "संपर्क")
fun Strings.packRoomsLine(rooms: Int, places: Int, beds: Int): String =
    pick("$rooms rooms in $places places · $beds people", "$places जगह में $rooms कमरे · $beds लोग", "$places जागी $rooms खोल्या · $beds लोक")
fun Strings.packRidesLine(rides: Int, stations: Int, food: Int): String =
    pick("$rides rides · $stations stations · $food food stops", "$rides सफ़र · $stations स्टेशन · $food खाने वाले", "$rides प्रवास · $stations स्टेशन · $food जेवणाची")
fun Strings.packWorkLine(tasks: Int, stages: Int): String =
    pick("$tasks tasks in $stages stages", "$stages हिस्सों में $tasks काम", "$stages टप्प्यांत $tasks कामे")
fun Strings.packContactsLine(n: Int): String = pick("$n people", "$n लोग", "$n लोक")
fun Strings.packSkipped(n: Int): String = pick("$n rows left out", "$n पंक्तियाँ छोड़ीं", "$n ओळी वगळल्या")
val Strings.packAdd: String get() = pick("Add", "जोड़ें", "जोडा")
val Strings.packAdding: String get() = pick("Adding…", "जोड़ रहे हैं…", "जोडत आहे…")
fun Strings.packDone(rooms: Int, rides: Int, tasks: Int, contacts: Int): String =
    pick(
        "Added: $rooms rooms, $rides rides, $tasks tasks, $contacts contacts",
        "जुड़े: $rooms कमरे, $rides सफ़र, $tasks काम, $contacts संपर्क",
        "जोडले: $rooms खोल्या, $rides प्रवास, $tasks कामे, $contacts संपर्क",
    )
val Strings.packAgain: String get() = pick("Adding the same file again updates, it does not double.", "वही फ़ाइल दोबारा जोड़ने पर दोहराव नहीं होता, बस बदलाव आते हैं।", "तीच फाइल पुन्हा जोडल्यास दुप्पट होत नाही, फक्त बदल येतात.")
val Strings.packFailed: String get() = pick("Could not read this file. Save it as .xlsx and try again.", "यह फ़ाइल नहीं पढ़ी जा सकी। इसे .xlsx में सहेजकर फिर कोशिश करें।", "ही फाइल वाचता आली नाही. .xlsx मध्ये जतन करून पुन्हा प्रयत्न करा.")
