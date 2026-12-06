package com.utkarshkabra.mangalsarthi.i18n

/* Text for the save bar and the "unsaved changes" question on edit screens. */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

val Strings.unsavedTitle: String
    get() = pick("Save changes?", "बदलाव सेव करें?", "बदल सेव्ह करायचे?")

val Strings.unsavedBody: String
    get() = pick(
        "You changed this but haven't saved it yet.",
        "आपने बदलाव किए हैं, पर अभी सेव नहीं किए।",
        "तुम्ही बदल केले आहेत, पण अजून सेव्ह केले नाहीत.",
    )

val Strings.dontSave: String
    get() = pick("Don't save", "सेव न करें", "सेव्ह करू नका")

val Strings.saveAndShare: String
    get() = pick("Save and send on WhatsApp", "सेव करके WhatsApp पर भेजें", "सेव्ह करून WhatsApp वर पाठवा")
