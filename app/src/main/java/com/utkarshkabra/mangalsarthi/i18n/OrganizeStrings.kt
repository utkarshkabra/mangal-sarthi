package com.utkarshkabra.mangalsarthi.i18n

/*
 * Text for the separate Events / Duties tabs and for picking many contacts at once.
 * Words used across the app:
 *   Occasion (the whole wedding)  = आयोजन (hi) / समारंभ (mr)
 *   Event (Haldi, Mayra, Phere)   = कार्यक्रम
 *   Duty                          = ड्यूटी (hi) / जबाबदारी (mr)
 */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

val Strings.tabEvents: String
    get() = pick("Events", "कार्यक्रम", "कार्यक्रम")

val Strings.tabDuties: String
    get() = pick("Duties", "ड्यूटी", "जबाबदाऱ्या")

val Strings.noEvents: String
    get() = pick(
        "No events yet. Tap \"Add event\".",
        "अभी कोई कार्यक्रम नहीं। \"कार्यक्रम जोड़ें\" दबाएं।",
        "अजून कोणताही कार्यक्रम नाही. \"कार्यक्रम जोडा\" दाबा.",
    )

val Strings.allEvents: String
    get() = pick("All events", "सभी कार्यक्रम", "सर्व कार्यक्रम")

val Strings.noDate: String
    get() = pick("No date", "तारीख नहीं", "तारीख नाही")

val Strings.chooseEventForDuty: String
    get() = pick(
        "Which event is this duty for?",
        "यह ड्यूटी किस कार्यक्रम की है?",
        "ही जबाबदारी कोणत्या कार्यक्रमाची आहे?",
    )

fun Strings.myDutiesCount(n: Int): String =
    pick(if (n == 1) "⭐ 1 mine" else "⭐ $n mine", "⭐ मेरी $n", "⭐ माझ्या $n")

fun Strings.unassignedCount(n: Int): String =
    pick("$n without people", "$n में कोई नहीं", "$n ला कोणी नाही")

// ---- picking many contacts ----

val Strings.pickContacts: String
    get() = pick("Choose contacts", "कॉन्टैक्ट चुनें", "कॉन्टॅक्ट निवडा")

val Strings.contactsPermissionHelp: String
    get() = pick(
        "To tick many people at once, allow Mangal Sarthi to see your contacts. They are only read on your phone and never sent anywhere.",
        "एक साथ कई लोगों को चुनने के लिए मंगल सारथी को कॉन्टैक्ट देखने की अनुमति दें। ये सिर्फ आपके फोन में पढ़े जाते हैं, कहीं भेजे नहीं जाते।",
        "एकाच वेळी अनेक लोक निवडण्यासाठी मंगल सारथीला कॉन्टॅक्ट पाहण्याची परवानगी द्या. ते फक्त तुमच्या फोनमध्ये वाचले जातात, कुठेही पाठवले जात नाहीत.",
    )

val Strings.allowContacts: String
    get() = pick("Allow", "अनुमति दें", "परवानगी द्या")

val Strings.pickOneInstead: String
    get() = pick("Pick one at a time", "एक-एक करके चुनें", "एकेक करून निवडा")

val Strings.noContactsFound: String
    get() = pick("No contacts with a mobile number found", "मोबाइल नंबर वाला कोई कॉन्टैक्ट नहीं मिला", "मोबाईल नंबर असलेला कोणताही कॉन्टॅक्ट सापडला नाही")

val Strings.loadingContacts: String
    get() = pick("Loading contacts…", "कॉन्टैक्ट लोड हो रहे हैं…", "कॉन्टॅक्ट लोड होत आहेत…")

fun Strings.addSelected(n: Int): String =
    pick(if (n == 1) "Add 1 person" else "Add $n people", "$n लोग जोड़ें", "$n लोक जोडा")

fun Strings.peopleAdded(n: Int): String =
    pick(if (n == 1) "1 person added" else "$n people added", "$n लोग जोड़े गए", "$n लोक जोडले")

// ---- people saved without a number ----

val Strings.noNumber: String
    get() = pick("No number", "नंबर नहीं", "नंबर नाही")

val Strings.numberFromContacts: String
    get() = pick("Take the number from contacts", "कॉन्टैक्ट से नंबर लें", "कॉन्टॅक्टमधून नंबर घ्या")

fun Strings.withoutNumber(n: Int): String =
    pick("Without number ($n)", "बिना नंबर ($n)", "नंबर नसलेले ($n)")
