package com.utkarshkabra.mangalsarthi.i18n

/* Text for leaving / handing over / ending an aayojan, bringing back an earlier plan,
 * change alerts, loud alarms, and what the organiser sees about each person ("seen", ticks, status). */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

// ----- Notification channels -----

val Strings.chgChannel: String get() = pick("Plan changes", "प्लान में बदलाव", "प्लानमधील बदल")
val Strings.chgChannelDesc: String
    get() = pick("When someone changes your duties", "जब कोई आपकी ड्यूटी बदले", "जेव्हा कोणी तुमची जबाबदारी बदलते")
val Strings.loudChannel: String get() = pick("Loud duty alarms", "ज़ोर वाले ड्यूटी अलार्म", "मोठ्या आवाजातील अलार्म")
val Strings.loudChannelDesc: String
    get() = pick("Rings like an alarm until you tap Seen", "\"देख लिया\" दबाने तक अलार्म की तरह बजता है", "\"पाहिले\" दाबेपर्यंत अलार्मसारखे वाजते")

// ----- Change alerts -----

fun Strings.chgTitleMine(n: Int): String =
    pick(if (n == 1) "Your duty changed" else "$n of your duties changed", if (n == 1) "आपकी ड्यूटी में बदलाव" else "आपकी $n ड्यूटी में बदलाव", if (n == 1) "तुमच्या जबाबदारीत बदल" else "तुमच्या $n जबाबदाऱ्यांमध्ये बदल")
fun Strings.chgTitlePlan(n: Int): String =
    pick(if (n == 1) "1 change in the plan" else "$n changes in the plan", "प्लान में $n बदलाव", "प्लानमध्ये $n बदल")
fun Strings.chgNew(title: String): String = pick("New duty: $title", "नई ड्यूटी: $title", "नवीन जबाबदारी: $title")
fun Strings.chgRemoved(title: String): String = pick("Removed from: $title", "ड्यूटी से हटाया गया: $title", "जबाबदारीतून काढले: $title")
fun Strings.chgWhen(title: String, old: String, new: String): String = "$title: $old → $new"
fun Strings.chgPlace(title: String, venue: String): String = "$title: 📍 $venue"
fun Strings.chgOther(title: String): String = pick("$title: details changed", "$title: जानकारी बदली", "$title: माहिती बदलली")
val Strings.chgTapToSee: String get() = pick("Tap to see", "देखने के लिए दबाएं", "पाहण्यासाठी दाबा")
val Strings.seenAction: String get() = pick("Seen", "देख लिया", "पाहिले")
fun Strings.nStartNow(title: String): String = pick("▶️ Now: $title", "▶️ अभी: $title", "▶️ आता: $title")

// ----- "Your duty changed" bar in the plan -----

val Strings.bannerChanged: String get() = pick("Your duty has changed", "आपकी ड्यूटी में बदलाव हुआ है", "तुमच्या जबाबदारीत बदल झाला आहे")
val Strings.bannerSee: String get() = pick("See", "देखें", "पहा")

// ----- What the organiser sees about each person -----

fun Strings.seenAtText(time: String): String = pick("✓ Seen $time", "✓ देखा $time", "✓ पाहिले $time")
val Strings.notSeenYet: String get() = pick("Hasn't seen the change yet", "बदलाव अभी नहीं देखा", "बदल अजून पाहिला नाही")
val Strings.notJoined: String get() = pick("Not joined the live plan", "लाइव प्लान से नहीं जुड़े", "लाइव प्लानशी जोडले नाहीत")
fun Strings.stateLine(state: String, time: String): String = "$state · $time"
fun Strings.tickedBy(names: String): String = pick("ticked by $names", "$names ने टिक किया", "$names यांनी टिक केले")

// ----- Loud alarm -----

val Strings.loudTitle: String get() = pick("Ring loudly", "ज़ोर से बजाएं", "मोठ्याने वाजवा")
val Strings.loudHelp: String
    get() = pick("Reminders ring like an alarm until \"Seen\" is tapped", "रिमाइंडर अलार्म की तरह बजेगा, जब तक \"देख लिया\" न दबाएं", "\"पाहिले\" दाबेपर्यंत रिमाइंडर अलार्मसारखे वाजेल")
val Strings.loudByOrganiser: String get() = pick("Turned on by the organiser", "आयोजक ने चालू किया है", "आयोजकांनी चालू केले आहे")

// ----- Leaving, handing over, ending -----

val Strings.careTitle: String get() = pick("Leave or close", "आयोजन छोड़ें या बंद करें", "आयोजन सोडा किंवा बंद करा")
val Strings.moreOptions: String get() = pick("More", "और", "आणखी")
val Strings.leaveOccasion: String get() = pick("Leave this aayojan", "आयोजन से हटें", "आयोजनातून बाहेर पडा")
val Strings.leaveHelp: String
    get() = pick("It goes from your phone only. Everyone else keeps it as it is.", "यह सिर्फ़ आपके फ़ोन से हटेगा। बाकी सबके पास वैसा ही रहेगा।", "हे फक्त तुमच्या फोनवरून जाईल. बाकी सर्वांकडे तसेच राहील.")
fun Strings.leaveConfirmTitle(name: String): String = pick("Leave \"$name\"?", "\"$name\" से हटें?", "\"$name\" मधून बाहेर पडायचे?")
val Strings.tellOrganiser: String get() = pick("Tell the organiser on WhatsApp", "आयोजक को WhatsApp पर बताएं", "आयोजकांना WhatsApp वर कळवा")
fun Strings.leftMessage(me: String, occ: String): String = pick(
    "Hello, this is $me. I have left \"$occ\" in Mangal Sarthi. Please give my duties to someone else.",
    "नमस्ते, मैं $me। मैं मंगल सारथी में \"$occ\" आयोजन से हट गया/गई हूँ। कृपया मेरी ड्यूटी किसी और को दे दें।",
    "नमस्कार, मी $me. मी मंगल सारथीमध्ये \"$occ\" आयोजनातून बाहेर पडलो/पडले आहे. कृपया माझी जबाबदारी दुसऱ्या कोणाला द्या.",
)
val Strings.handOver: String get() = pick("Make someone else the organiser", "आयोजक बदलें", "आयोजक बदला")
val Strings.handOverHelp: String
    get() = pick("Choose a collaborator to take over. Then you can leave.", "किसी सहयोगी को आयोजक बनाएं। उसके बाद आप हट सकते हैं।", "एखाद्या सहकाऱ्याला आयोजक करा. त्यानंतर तुम्ही बाहेर पडू शकता.")
val Strings.handOverPick: String get() = pick("Choose the new organiser", "नया आयोजक चुनें", "नवीन आयोजक निवडा")
fun Strings.handOverConfirm(name: String): String = pick("Make $name the organiser?", "$name को आयोजक बनाएं?", "$name यांना आयोजक करायचे?")
val Strings.handOverNote: String
    get() = pick(
        "On a live plan they must have joined with the editing link to make changes.",
        "लाइव प्लान में बदलाव करने के लिए उन्हें बदलने वाले लिंक से जुड़ा होना चाहिए।",
        "लाइव प्लानमध्ये बदल करण्यासाठी ते बदल करणाऱ्या लिंकने जोडलेले असावेत.",
    )
val Strings.handOverNobody: String
    get() = pick("There is no one else in the plan with a phone number yet.", "प्लान में अभी फ़ोन नंबर वाला कोई और नहीं है।", "प्लानमध्ये अजून फोन नंबर असलेले दुसरे कोणी नाही.")
val Strings.handedOver: String get() = pick("The organiser has been changed", "आयोजक बदल दिया गया", "आयोजक बदलले")
val Strings.endOccasion: String get() = pick("End the aayojan", "आयोजन समाप्त करें", "आयोजन समाप्त करा")
val Strings.endHelp: String
    get() = pick("Everyone keeps the plan, but nobody can change it any more.", "सबके पास प्लान रहेगा, पर कोई उसे बदल नहीं पाएगा।", "सर्वांकडे प्लान राहील, पण कोणीही तो बदलू शकणार नाही.")
fun Strings.endNotYet(date: String): String =
    pick("You can end it after the last event ($date).", "आखिरी कार्यक्रम ($date) के बाद ही समाप्त कर सकते हैं।", "शेवटच्या कार्यक्रमानंतर ($date) समाप्त करू शकता.")
val Strings.endConfirm: String
    get() = pick(
        "End the aayojan? On everyone's phone it stays, for viewing only.",
        "आयोजन समाप्त करें? सबके फ़ोन पर यह सिर्फ़ देखने के लिए रहेगा।",
        "आयोजन समाप्त करायचे? सर्वांच्या फोनवर ते फक्त पाहण्यासाठी राहील.",
    )
val Strings.reopenOccasion: String get() = pick("Open it again", "फिर से खोलें", "पुन्हा उघडा")
val Strings.removeFromPhone: String get() = pick("Remove from my phone", "मेरे फ़ोन से हटाएं", "माझ्या फोनवरून काढा")
val Strings.removeBlocked: String
    get() = pick(
        "You are the only organiser. Make someone else the organiser first, or end the aayojan after its last day.",
        "आप अकेले आयोजक हैं। पहले किसी और को आयोजक बनाएं, या आखिरी दिन के बाद आयोजन समाप्त करें।",
        "तुम्ही एकटेच आयोजक आहात. आधी दुसऱ्या कोणाला आयोजक करा, किंवा शेवटच्या दिवसानंतर आयोजन समाप्त करा.",
    )
val Strings.endedNote: String
    get() = pick("This aayojan has ended. The plan is for viewing only.", "यह आयोजन समाप्त हो चुका है। प्लान सिर्फ़ देखने के लिए है।", "हे आयोजन समाप्त झाले आहे. प्लान फक्त पाहण्यासाठी आहे.")

// ----- Bringing back an earlier plan -----

val Strings.restorePlan: String get() = pick("Bring back an earlier plan", "पुराना प्लान वापस लाएं", "जुना प्लान परत आणा")
val Strings.restoreHelp: String
    get() = pick("The plan as it was at the start of any of the last 7 days", "पिछले 7 दिनों में किसी भी दिन की शुरुआत वाला प्लान", "मागील 7 दिवसांपैकी कोणत्याही दिवसाच्या सुरुवातीचा प्लान")
val Strings.restoreNone: String
    get() = pick(
        "No earlier copy yet. A copy is kept each day, just before the first change.",
        "अभी कोई पुरानी कॉपी नहीं है। हर दिन पहले बदलाव से ठीक पहले एक कॉपी रखी जाती है।",
        "अजून जुनी प्रत नाही. दररोज पहिल्या बदलाच्या आधी एक प्रत ठेवली जाते.",
    )
fun Strings.restoreItem(date: String, events: Int, duties: Int): String =
    pick("Start of $date · $events events · $duties duties", "$date की शुरुआत · $events कार्यक्रम · $duties ड्यूटी", "$date ची सुरुवात · $events कार्यक्रम · $duties जबाबदाऱ्या")
fun Strings.restoreConfirm(date: String): String = pick(
    "Bring back the plan from the start of $date? It replaces the current plan, for everyone on a live plan.",
    "$date की शुरुआत वाला प्लान वापस लाएं? यह अभी वाले प्लान की जगह लेगा (लाइव प्लान में सबके लिए)।",
    "$date च्या सुरुवातीचा प्लान परत आणायचा? तो सध्याच्या प्लानची जागा घेईल (लाइव प्लानमध्ये सर्वांसाठी).",
)
val Strings.restored: String get() = pick("The earlier plan is back", "पुराना प्लान वापस आ गया", "जुना प्लान परत आला")

// ---------- The owner removes a live plan from the server ----------
val Strings.removeFromServer: String get() = pick("Also remove it from the server for everyone", "सर्वर से भी सबके लिए हटाएँ", "सर्व्हरवरूनही सर्वांसाठी काढा")
val Strings.removeFromServerHelp: String
    get() = pick(
        "Everyone keeps the copy on their phone; it just stops updating.",
        "सबके फ़ोन में अपनी कॉपी रहेगी, बस अपडेट आने बंद हो जाएँगे।",
        "सर्वांच्या फोनमध्ये प्रत राहील, फक्त अपडेट येणे बंद होईल.",
    )

// ---------- Settings: link to the privacy policy page ----------
val Strings.privacyPolicy: String get() = pick("Privacy policy", "गोपनीयता नीति", "गोपनीयता धोरण")

// ---------- ठहरना: ways to order the rooms ----------
val Strings.sortNumber: String get() = pick("By number", "नंबर से", "नंबरानुसार")
val Strings.sortSpace: String get() = pick("Most space", "ज़्यादा जगह", "जास्त जागा")
val Strings.sortFullest: String get() = pick("Fullest first", "भरे पहले", "भरलेल्या आधी")
val Strings.sortBiggest: String get() = pick("Biggest first", "बड़े पहले", "मोठ्या आधी")
val Strings.sortFloor: String get() = pick("By floor", "मंज़िल से", "मजल्यानुसार")
