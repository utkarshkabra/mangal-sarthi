package com.utkarshkabra.mangalsarthi.i18n

import com.utkarshkabra.mangalsarthi.ui.theme.Skin

/* Text for the app's colour skins and the new card layouts. */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

val Strings.appColour: String
    get() = pick("App colour", "ऐप का रंग", "ॲपचा रंग")

val Strings.appColourHelp: String
    get() = pick(
        "You can change this any time in Settings.",
        "इसे कभी भी सेटिंग्स में बदल सकते हैं।",
        "हे कधीही सेटिंग्जमध्ये बदलू शकता.",
    )

fun Strings.skinName(k: Skin): String = when (k) {
    Skin.KUMKUM -> pick("Kumkum", "कुमकुम", "कुंकू")
    Skin.GENDA -> pick("Marigold", "गेंदा", "झेंडू")
    Skin.MOR -> pick("Peacock", "मोरपंखी", "मोरपंखी")
}

val Strings.noOneYet: String
    get() = pick("No one yet", "अभी कोई नहीं", "अजून कोणी नाही")

val Strings.allSet: String
    get() = pick("All set", "सब तय", "सर्व ठरले")

val Strings.whatsApp: String
    get() = "WhatsApp"
