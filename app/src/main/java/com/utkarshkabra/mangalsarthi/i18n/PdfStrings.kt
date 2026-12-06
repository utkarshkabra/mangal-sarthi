package com.utkarshkabra.mangalsarthi.i18n

/* Text for the PDF downloads: the sheet, the "ready" dialog and the PDFs themselves. */

private fun Strings.pick(en: String, hi: String, mr: String): String = when (code) {
    "hi" -> hi
    "mr" -> mr
    else -> en
}

// ----- Choosing a PDF -----

val Strings.pdfDownload: String get() = pick("Download PDF", "PDF डाउनलोड", "PDF डाउनलोड")
val Strings.pdfDownloadHelp: String
    get() = pick("Programme, duties or contact list", "पूरा कार्यक्रम, ड्यूटी या संपर्क सूची", "कार्यक्रम, जबाबदाऱ्या किंवा संपर्क यादी")
val Strings.pdfSheetHelp: String
    get() = pick(
        "Each PDF is made fresh from the plan. If anything changes, just download again.",
        "हर बार ताज़ा PDF बनती है। कुछ बदले तो दोबारा डाउनलोड कर लें।",
        "प्रत्येक वेळी नवीन PDF बनते. काही बदलल्यास पुन्हा डाउनलोड करा.",
    )
val Strings.pdfProgram: String get() = pick("Full programme", "पूरा कार्यक्रम", "संपूर्ण कार्यक्रम")
val Strings.pdfProgramHelp: String
    get() = pick("Every event day by day, with its duties, team and samagri", "हर दिन के कार्यक्रम, उनकी ड्यूटी, टीम और सामग्री", "प्रत्येक दिवसाचे कार्यक्रम, जबाबदाऱ्या, टीम आणि साहित्य")
val Strings.pdfByDuty: String get() = pick("Duty checklist", "ड्यूटी अनुसार", "जबाबदारीनुसार")
val Strings.pdfByDutyHelp: String
    get() = pick("All duties in one list, with tick boxes and the team's numbers", "सारी ड्यूटी एक सूची में, टिक के डिब्बे और टीम के नंबर के साथ", "सर्व जबाबदाऱ्या एका यादीत, टिक बॉक्स आणि टीमच्या नंबरसह")
val Strings.pdfByPerson: String get() = pick("Duties by name", "नाम अनुसार ड्यूटी", "नावानुसार जबाबदाऱ्या")
val Strings.pdfByPersonHelp: String
    get() = pick("Each person with all their duties", "हर व्यक्ति और उसकी सारी ड्यूटी", "प्रत्येक व्यक्ती आणि त्यांच्या सर्व जबाबदाऱ्या")
val Strings.pdfOnePerson: String get() = pick("One person's duties", "किसी एक की ड्यूटी", "एका व्यक्तीच्या जबाबदाऱ्या")
val Strings.pdfOnePersonHelp: String
    get() = pick("Pick a name, handy to send them on WhatsApp", "नाम चुनें, उन्हें WhatsApp पर भेजने के लिए", "नाव निवडा, त्यांना WhatsApp वर पाठवण्यासाठी")
val Strings.pdfContacts: String get() = pick("Contact list", "संपर्क सूची", "संपर्क यादी")
val Strings.pdfContactsHelp: String
    get() = pick("Everyone's name, number and role, with vendors", "सबके नाम, नंबर और भूमिका, वेंडर के साथ", "सर्वांची नावे, नंबर आणि भूमिका, वेंडरसह")
val Strings.pdfChooseName: String get() = pick("Choose a name", "नाम चुनें", "नाव निवडा")
val Strings.pdfPersonButton: String get() = pick("Their duties as PDF", "इनकी ड्यूटी PDF", "यांच्या जबाबदाऱ्या PDF")

// ----- Making and sending -----

val Strings.pdfMaking: String get() = pick("Making the PDF…", "PDF बन रही है…", "PDF तयार होत आहे…")
val Strings.pdfReady: String get() = pick("PDF is ready", "PDF तैयार है", "PDF तयार आहे")
fun Strings.pdfPages(n: Int): String = pick(if (n == 1) "1 page" else "$n pages", "$n पेज", "$n पाने")
val Strings.pdfOpen: String get() = pick("Open", "खोलें", "उघडा")
val Strings.pdfShare: String get() = pick("Send on WhatsApp / share", "WhatsApp पर भेजें / शेयर", "WhatsApp वर पाठवा / शेअर")
val Strings.pdfSave: String get() = pick("Save to phone", "फ़ोन में सेव करें", "फोनमध्ये सेव्ह करा")
val Strings.pdfSaved: String get() = pick("Saved to your phone", "फ़ोन में सेव हो गई", "फोनमध्ये सेव्ह झाली")
val Strings.pdfNoViewer: String
    get() = pick("No app to open PDFs was found. Try sharing it instead.", "PDF खोलने वाला ऐप नहीं मिला। शेयर करके देखें।", "PDF उघडणारे ॲप सापडले नाही. शेअर करून पहा.")
val Strings.pdfFailed: String
    get() = pick("Could not make the PDF. Please try again.", "PDF नहीं बन पाई। फिर से कोशिश करें।", "PDF बनू शकली नाही. पुन्हा प्रयत्न करा.")

// ----- Inside the PDF -----

fun Strings.pdfDutiesOf(name: String): String = pick("Duties of $name", "$name की ड्यूटी", "$name यांच्या जबाबदाऱ्या")
fun Strings.pdfMadeOn(whenText: String): String = pick("Made $whenText", "बनाया: $whenText", "बनवले: $whenText")
fun Strings.pdfPage(n: Int, total: Int): String =
    if (total > 0) pick("Page $n of $total", "पेज $n / $total", "पान $n / $total") else pick("Page $n", "पेज $n", "पान $n")
fun Strings.pdfSummary(events: Int, duties: Int, people: Int): String =
    pick("$events events · $duties duties · $people people", "$events कार्यक्रम · $duties ड्यूटी · $people लोग", "$events कार्यक्रम · $duties जबाबदाऱ्या · $people लोक")
fun Strings.pdfPeopleCount(n: Int): String = pick(if (n == 1) "1 person" else "$n people", "$n लोग", "$n लोक")
val Strings.pdfColTime: String get() = pick("Time", "समय", "वेळ")
val Strings.pdfColDayTime: String get() = pick("Day & time", "दिन व समय", "दिवस व वेळ")
val Strings.pdfColDuty: String get() = pick("Duty", "ड्यूटी", "जबाबदारी")
val Strings.pdfColTeam: String get() = pick("Who will do it", "कौन करेगा", "कोण करणार")
val Strings.pdfColSamagri: String get() = pick("Samagri", "सामग्री", "साहित्य")
val Strings.pdfColPlace: String get() = pick("Place", "स्थान", "ठिकाण")
val Strings.pdfColName: String get() = pick("Name", "नाम", "नाव")
val Strings.pdfColMobile: String get() = pick("Mobile", "मोबाइल", "मोबाईल")
val Strings.pdfColRole: String get() = pick("Role", "भूमिका", "भूमिका")
val Strings.pdfColDuties: String get() = pick("Duties", "ड्यूटी", "जबाबदाऱ्या")
val Strings.pdfColWork: String get() = pick("Work", "काम", "काम")
val Strings.pdfDaily: String get() = pick("Every day / throughout", "रोज़ की / पूरे आयोजन की ड्यूटी", "दररोज / संपूर्ण समारंभ")
val Strings.pdfKaryakarta: String get() = pick("Karyakarta", "कार्यकर्ता", "कार्यकर्ता")
val Strings.pdfNoDate: String get() = pick("Date not set", "तारीख तय नहीं", "तारीख ठरलेली नाही")
val Strings.pdfNoDuties: String get() = pick("No duties yet", "अभी कोई ड्यूटी नहीं", "अजून जबाबदारी नाही")
val Strings.pdfNoOne: String get() = pick("No one yet", "अभी कोई नहीं", "अजून कोणी नाही")
val Strings.pdfVendors: String get() = pick("Vendors", "वेंडर", "वेंडर")
val Strings.pdfWithoutDuty: String get() = pick("No duty yet", "जिनकी अभी कोई ड्यूटी नहीं", "ज्यांना अजून जबाबदारी नाही")
