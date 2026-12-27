package com.utkarshkabra.mangalsarthi.i18n

import com.utkarshkabra.mangalsarthi.share.StayList

/* Text for ठहरने की सूची: everyone staying in a city in one PDF list, in the order chosen. */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

val Strings.stayListPdf: String get() = pick("Stay list", "ठहरने की सूची", "राहण्याची यादी")
val Strings.stayListHelp: String
    get() = pick(
        "Everyone in one list, city by city and hotel by hotel; sort it as you like",
        "सब लोग एक सूची में, शहर और होटल के हिसाब से; अपनी पसंद के क्रम में",
        "सर्वजण एका यादीत, शहर आणि हॉटेलनुसार; हव्या त्या क्रमाने",
    )
val Strings.stayListWhich: String get() = pick("Which city", "किस शहर की", "कोणत्या शहराची")
val Strings.stayListAllCities: String get() = pick("All cities", "सब शहर", "सर्व शहरे")
val Strings.stayListOrder: String get() = pick("Sort by", "किस क्रम से", "कोणत्या क्रमाने")
val Strings.stayListLayout: String get() = pick("Layout", "सूची कैसी हो", "यादी कशी हवी")
val Strings.stayListByHotel: String get() = pick("Hotel by hotel", "हर होटल अलग", "प्रत्येक हॉटेल वेगळे")
val Strings.stayListFlat: String get() = pick("Whole city in one list", "पूरे शहर की एक सूची", "संपूर्ण शहराची एक यादी")
val Strings.stayListTick: String get() = pick("Empty tick box on each row", "हर नाम पर टिक का खाली डिब्बा", "प्रत्येक नावापुढे टिकसाठी रिकामा चौकोन")
val Strings.stayListLetters: String get() = pick("Alphabet", "अक्षरों का क्रम", "अक्षरांचा क्रम")
fun Strings.stayListAlphabet(abc: Boolean): String = if (abc) "A-B-C" else "अ-आ-क-ख"
val Strings.stayListMake: String get() = pick("Make PDF", "PDF बनाएँ", "PDF बनवा")
val Strings.stayListNobody: String get() = pick("Nobody has a room here yet.", "यहाँ अभी किसी को कमरा नहीं मिला।", "इथे अजून कोणालाही खोली मिळालेली नाही.")
fun Strings.stayListNoRoom(): String = pick("Without a room", "बिना कमरे", "खोलीशिवाय")
val Strings.stayListColPeople: String get() = pick("Pax", "लोग", "लोक")
val Strings.stayListColFrom: String get() = pick("From", "कहाँ से", "कुठून")
fun Strings.stayListSortedBy(what: String): String = pick("Sorted by: $what", "क्रम: $what", "क्रम: $what")

fun Strings.stayListSort(sort: StayList.Sort): String = when (sort) {
    StayList.Sort.ROOM -> pick("Room number", "कमरा नंबर", "खोली क्रमांक")
    StayList.Sort.NAME -> pick("Name", "नाम", "नाव")
    StayList.Sort.SURNAME -> pick("Surname", "उपनाम", "आडनाव")
    StayList.Sort.NUMBER -> pick("Yatri number", "यात्री नंबर", "यात्री क्रमांक")
    StayList.Sort.GROUP -> pick("Referred by", "किसके द्वारा", "कोणामार्फत")
    StayList.Sort.FROM -> pick("From where", "कहाँ से", "कुठून")
    StayList.Sort.AGE -> pick("Age (oldest first)", "उम्र (बड़े पहले)", "वय (मोठे आधी)")
}
