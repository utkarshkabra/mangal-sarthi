package com.utkarshkabra.mangalsarthi.data

/**
 * Writes a name saved in English in Hindi, the way it is said at a function:
 * "Ramesh Sharma" -> "रमेश जी शर्मा".
 *
 * Everything happens on the phone. Common first names and surnames come from the list below,
 * which has the spellings people actually use; any other word is written from its sound by the
 * rules in [word]. Those rules are a good guess, not always right, so the English name is always
 * kept beside the Hindi one and either can be changed by hand.
 */
object HindiNames {

    fun hasLatin(s: String): Boolean = s.any { it in 'a'..'z' || it in 'A'..'Z' }
    fun hasDevanagari(s: String): Boolean = s.any { it in 'ऀ'..'ॿ' }

    /** A new person from a phone contact: the Hindi name to show, the English one kept beside it. */
    fun newPerson(contactName: String, phone: String): Person {
        val en = contactName.trim()
        return Person(Ids.new(), fromEnglish(en) ?: en, nameEn = if (hasLatin(en)) en else toEnglish(en), phone = phone)
    }

    /**
     * "Ramesh Sharma" -> "रमेश जी शर्मा", "Sunita ji Gupta" -> "सुनीता जी गुप्ता", "Ramesh Mama" -> "रमेश मामा".
     * Null when the name is already in Hindi or has nothing to write.
     */
    fun fromEnglish(english: String): String? {
        if (hasDevanagari(english) || !hasLatin(english)) return null
        val cleaned = english
            .replace(Regex("""\(.*?\)|\[.*?]"""), " ")      // "(Pune)", "[Caterer]"
            .replace(Regex("""[^A-Za-z\s.]"""), " ")
            .replace('.', ' ')
            .lowercase()
        var tokens = cleaned.split(Regex("""\s+""")).filter { it.isNotBlank() }
        val doctor = tokens.firstOrNull() == "dr"
        tokens = tokens.dropWhile { it in titles }.filter { it !in junk && it != "ji" && it != "jee" }
        // "Babitaji" -> "babita"; a name that really ends in "ji" (Balaji) is in the list and stays.
        tokens = tokens.map { t ->
            val cut = when {
                t in dictionary -> null
                t.endsWith("jee") && t.length >= 6 -> t.dropLast(3)
                t.endsWith("ji") && t.length >= 5 -> t.dropLast(2)
                else -> null
            }
            cut ?: t
        }
        if (tokens.isEmpty()) return null

        val words = tokens.map { relations[it] ?: word(it) }
        val withJi = when {
            tokens.any { it in relations } -> words.joinToString(" ")
            words.size == 1 -> words[0] + " जी"
            else -> words.dropLast(1).joinToString(" ") + " जी " + words.last()
        }
        return (if (doctor) "डॉ. " else "") + withJi
    }

    /** One English word in Hindi. [whole] is false for a piece of a longer word. */
    fun word(english: String, whole: Boolean = true): String {
        val w = english.lowercase().filter { it in 'a'..'z' }
        if (w.isEmpty()) return ""
        dictionary[w]?.let { return it }
        // Initials: "K", "MK".
        if (w.length <= 3 && w.none { it in "aeiou" }) return w.map { letters[it] ?: "" }.joinToString(".") + if (w.length > 1) "." else ""
        // Common endings: Dhanraj, Motilal, Kasliwal, Surendra, Gagrani.
        for ((end, hi) in endings) {
            if (!w.endsWith(end) || w.length - end.length < 2) continue
            val start = word(w.dropLast(end.length), whole = false)
            // An ending that starts with a vowel sign needs a consonant before it.
            if (hi.first() in 'ा'..'ौ' && start.lastOrNull()?.let { it in 'क'..'ह' || it == '़' } != true) continue
            return start + hi
        }
        // Joined names: "Ramkumar" = "Ram" + "Kumar", "Omprakash" = "Om" + "Prakash".
        for (cut in w.length - 2 downTo 2) {
            val a = dictionary[w.substring(0, cut)] ?: continue
            val b = dictionary[w.substring(cut)] ?: continue
            return a + b
        }
        return bySound(w, whole)
    }

    // ---------- Hindi to English, so people can be found by typing in English ----------

    /** "बबिता जी जाजू" -> "Babita Jaju". Empty when the name has no Hindi in it. */
    fun toEnglish(hindi: String): String {
        if (!hasDevanagari(hindi)) return ""
        return hindi.split(Regex("""[\s,.()]+"""))
            .filter { it.isNotBlank() }
            .dropWhile { it in hindiTitles }
            .filter { it != "जी" }
            .mapNotNull { w ->
                val base = if (w.endsWith("जी") && w.length > 3 && w !in reverse) w.dropLast(2) else w
                val en = if (hasDevanagari(base)) reverse[base] ?: romanize(base) else base
                en.takeIf { it.isNotBlank() }?.replaceFirstChar { it.uppercase() }
            }
            .joinToString(" ")
    }

    /** Whether a person matches what was typed in search, in Hindi or English, spelt any common way. */
    fun matches(p: Person, query: String): Boolean {
        val q = query.trim()
        if (q.isEmpty()) return true
        if (p.name.contains(q, true) || p.nameEn.contains(q, true)) return true
        if (q.any { it.isDigit() } && p.phone.contains(q.filter { it.isDigit() })) return true
        val key = searchKey(q)
        if (key.isEmpty()) return false
        return searchKey(p.nameEn).contains(key) || searchKey(toEnglish(p.name)).contains(key) || searchKey(p.name).contains(key)
    }

    /** Spellings that sound alike look alike here: Pooja/Puja, Shweta/Sweta, Agarwal/Agrawal, Jaju/Jajoo. */
    private fun searchKey(s: String): String {
        var k = s.lowercase().filter { it in 'a'..'z' }
        if (k.isEmpty()) return ""
        k = k.replace("ee", "i").replace("oo", "u").replace("ou", "au").replace("w", "v").replace("ph", "f")
            .replace("z", "j").replace("q", "k").replace("ck", "k").replace("y", "i").replace("h", "")
        k = k.replace(Regex("(.)\\1+"), "$1")
        return k
    }

    private val hindiTitles = setOf("श्री", "श्रीमती", "श्रीमान", "सौ", "स्व", "डॉ", "कु")

    /** Hindi spelling -> the English spelling from the list of names. */
    private val reverse: Map<String, String> by lazy {
        val m = HashMap<String, String>()
        for ((en, hi) in dictionary) m.putIfAbsent(hi, en)
        for ((en, hi) in relations) m.putIfAbsent(hi, en)
        m
    }

    private val hiConsonants = mapOf(
        'क' to "k", 'ख' to "kh", 'ग' to "g", 'घ' to "gh", 'ङ' to "n", 'च' to "ch", 'छ' to "chh", 'ज' to "j",
        'झ' to "jh", 'ञ' to "n", 'ट' to "t", 'ठ' to "th", 'ड' to "d", 'ढ' to "dh", 'ण' to "n", 'त' to "t",
        'थ' to "th", 'द' to "d", 'ध' to "dh", 'न' to "n", 'प' to "p", 'फ' to "ph", 'ब' to "b", 'भ' to "bh",
        'म' to "m", 'य' to "y", 'र' to "r", 'ल' to "l", 'ळ' to "l", 'व' to "v", 'श' to "sh", 'ष' to "sh",
        'स' to "s", 'ह' to "h", 'क़' to "k", 'ख़' to "kh", 'ग़' to "g", 'ज़' to "z",
        'ड़' to "d", 'ढ़' to "dh", 'फ़' to "f", 'य़' to "y", '' to "gy",
    )
    private val withNukta = mapOf("ज" to "z", "फ" to "f", "ड" to "d", "ढ" to "dh", "क" to "k", "ग" to "g", "ख" to "kh")
    private val hiVowels = mapOf(
        'अ' to "a", 'आ' to "a", 'इ' to "i", 'ई' to "i", 'उ' to "u", 'ऊ' to "u", 'ए' to "e", 'ऐ' to "ai",
        'ओ' to "o", 'औ' to "au", 'ऋ' to "ri",
    )
    private val hiMatras = mapOf(
        'ा' to "a", 'ि' to "i", 'ी' to "I", 'ु' to "u", 'ू' to "U", 'े' to "e", 'ै' to "ai", 'ो' to "o",
        'ौ' to "au", 'ृ' to "ri", 'ॅ' to "e", 'ॉ' to "o",
    )

    /** One Hindi word written in English letters, leaving out the a that is not said (कमलेश -> kamlesh). */
    private fun romanize(word: String): String {
        class Part(var c: String, var v: String?, val nasal: Boolean = false)
        // v: "*" = the a every consonant carries, "" = not said, null = joined to the next (्).
        val parts = mutableListOf<Part>()
        val w = word.replace("ज्ञ", "")
        for (ch in w) {
            when {
                ch in hiConsonants -> parts += Part(hiConsonants.getValue(ch), "*")
                ch == '़' -> parts.lastOrNull()?.let { last ->
                    withNukta.entries.firstOrNull { hiConsonants[it.key[0]] == last.c }?.let { last.c = it.value }
                }
                ch in hiMatras -> parts.lastOrNull()?.let { it.v = hiMatras.getValue(ch) }
                ch == '्' -> parts.lastOrNull()?.let { it.v = null }
                ch in hiVowels -> parts += Part("", hiVowels.getValue(ch))
                ch == 'ं' || ch == 'ँ' -> parts += Part("n", null, nasal = true)
                ch == 'ः' -> parts += Part("h", null)
            }
        }
        if (parts.isEmpty()) return ""
        // The last consonant does not say its a (राम -> ram), except after a joined letter ending in r/y/v (चंद्र -> chandra).
        val last = parts.last()
        if (parts.size > 1 && last.v == "*" && !(parts[parts.size - 2].v == null && last.c in setOf("r", "y", "v"))) last.v = ""
        // A middle a between two sounded syllables is not said either (सपना -> sapna, छापरवाल -> chhaparwal).
        for (i in parts.size - 2 downTo 1) {
            val p = parts[i]
            val prev = parts[i - 1]
            val next = parts[i + 1]
            if (p.v == "*" && p.c.isNotEmpty() && !p.nasal && !prev.v.isNullOrEmpty() && next.c.isNotEmpty() && !next.nasal && !next.v.isNullOrEmpty()) p.v = ""
        }
        val firstVowel = parts.indexOfFirst { !it.v.isNullOrEmpty() }
        val sb = StringBuilder()
        parts.forEachIndexed { i, p ->
            if (p.nasal) {
                val nextC = parts.getOrNull(i + 1)?.c ?: ""
                sb.append(if (nextC in setOf("p", "ph", "b", "bh", "m")) "m" else "n")
                return@forEachIndexed
            }
            sb.append(p.c)
            sb.append(
                when (p.v) {
                    "*" -> "a"
                    "I" -> if (i == firstVowel && i != parts.lastIndex) "ee" else "i"   // दीपक deepak, सुनील sunil, राठी rathi
                    "U" -> if (i == firstVowel && i != parts.lastIndex) "oo" else "u"   // पूजा pooja, जाजू jaju
                    null -> ""
                    else -> p.v
                },
            )
        }
        return sb.toString().replace(Regex("va(l|la)$"), "wa$1")   // Porwal, Agarwal, Jhunjhunwala
    }

    // ---------- Writing a word from its sound ----------

    private class Sound(val c: String? = null, val v: String? = null) {
        val isVowel get() = v != null
    }

    private val consonantKeys = listOf(
        "chh", "ksh", "kh", "gh", "ch", "jh", "th", "dh", "ph", "bh", "sh", "gy",
        "b", "c", "d", "f", "g", "h", "j", "k", "l", "m", "n", "p", "q", "r", "s", "t", "v", "w", "y", "z", "x",
    )
    private val vowelKeys = listOf("aa", "ai", "au", "ee", "ii", "oo", "ou", "a", "e", "i", "o", "u", "~")

    private val consonantSign = mapOf(
        "b" to "ब", "bh" to "भ", "c" to "क", "ch" to "च", "chh" to "छ", "cch" to "च्छ", "d" to "द", "dh" to "ध",
        "f" to "फ़", "g" to "ग", "gh" to "घ", "gy" to "ज्ञ", "h" to "ह", "j" to "ज", "jh" to "झ", "k" to "क",
        "kh" to "ख", "ksh" to "क्ष", "l" to "ल", "m" to "म", "n" to "न", "p" to "प", "ph" to "फ", "q" to "क",
        "r" to "र", "s" to "स", "sh" to "श", "t" to "त", "th" to "थ", "v" to "व", "w" to "व", "y" to "य",
        "z" to "ज़", "x" to "क्स",
    )

    private fun tokenize(w0: String, whole: Boolean): List<Sound> {
        var w = w0.replace("ck", "k")
            .replace(Regex("c(?=[eiy])"), "s")
        // "Pinky" -> "pinkee": a closing y after a consonant sounds like ee.
        if (whole && w.length > 2 && w.endsWith("y") && w[w.length - 2] !in "aeiou") w = w.dropLast(1) + "ee"
        // "Krishna", "Kriti" -> कृ; "Trupti", "Mrunal", "Pruthvi" -> ृ.
        w = w.replace(Regex("^kri(?=[^aeiou])"), "k~")
            .replace(Regex("(?<=^|[aeiou])(bh|dh|gh|[kgtdpmvnb])ru(?=[^aeiou])"), "$1~")
        val out = mutableListOf<Sound>()
        var i = 0
        while (i < w.length) {
            val v = vowelKeys.firstOrNull { w.startsWith(it, i) }
            if (v != null) { out += Sound(v = v); i += v.length; continue }
            val c = consonantKeys.firstOrNull { w.startsWith(it, i) }
            if (c != null) {
                // "Ichha" -> इच्छा: chh after a vowel is doubled.
                val key = if (c == "chh" && out.lastOrNull()?.isVowel == true) "cch" else c
                out += Sound(c = key); i += c.length; continue
            }
            i++
        }
        return out
    }

    private fun bySound(w: String, whole: Boolean): String {
        val u = tokenize(w, whole)
        if (u.isEmpty()) return ""
        val last = u.lastIndex
        val vowelAt = u.indices.filter { u[it].isVowel }

        // "Kabra", "Jaju", "Asha": a word of two sounds that ends in a vowel says its first a long.
        var longA = -1
        if (whole && vowelAt.size == 2 && vowelAt[1] == last && u[vowelAt[0]].v == "a" && vowelAt[0] <= 1) {
            val between = vowelAt[1] - vowelAt[0] - 1
            val c1 = u.getOrNull(vowelAt[0] + 1)?.c
            val c2 = u.getOrNull(vowelAt[0] + 2)?.c
            if (between == 1 || (between == 2 && c2 == "r" && c1 != null && !needsHalant(c1, "r"))) longA = vowelAt[0]
        }

        val sb = StringBuilder()
        var seenVowel = false
        var lastR = -10        // where the last र / ऋ was, for the ण rule
        var blocked = false    // a sound since then that keeps न as न
        var prevWasSha = false
        var i = 0
        while (i <= last) {
            val cur = u[i]
            if (cur.isVowel) {
                val before = u.getOrNull(i - 1)?.v
                if (before in setOf("i", "ee", "ii") && cur.v in setOf("a", "aa", "o", "u")) {
                    sb.append("य").append(matra(cur.v!!, i == last, false))   // Sonia सोनिया, Taparia
                } else {
                    sb.append(independent(cur.v!!, i == last, i == longA))
                }
                seenVowel = true
                if (cur.v == "~") { lastR = i; blocked = false }
                i++
                continue
            }
            val c = cur.c!!
            val next = u.getOrNull(i + 1)
            var sign = letterFor(c, u, i)

            // न after र or ष, with nothing between that stops it, is ण: Arun अरुण, Karan करण, Krishna कृष्ण.
            if (c == "n" && (prevWasSha || (lastR >= 0 && !blocked)) && !(next?.c in dentals)) sign = "ण"
            prevWasSha = sign == "ष"
            when (c) {
                "r" -> { lastR = i; blocked = false }
                in natvaAllowed -> {}
                else -> blocked = true
            }

            when {
                next == null -> sb.append(sign)
                next.isVowel -> {
                    sb.append(sign).append(matra(next.v!!, i + 1 == last, i + 1 == longA))
                    seenVowel = true
                    if (next.v == "~") { lastR = i + 1; blocked = false }
                    i += 2
                    continue
                }
                seenVowel && anusvara(c, next.c!!, u.getOrNull(i + 2)?.c) -> sb.append("ं")
                !seenVowel || needsHalant(c, next.c!!) -> sb.append(sign).append("्")
                else -> sb.append(sign)
            }
            i++
        }
        return sb.toString()
    }

    private val dentals = setOf("t", "th", "d", "dh", "n")
    private val natvaAllowed = setOf("k", "kh", "g", "gh", "p", "ph", "b", "bh", "m", "y", "v", "w")

    /** श or ष: ष before ट/ठ/ण/प/क (Pushpa, Vishnu, Nishtha), after र (Harsh, Varsha), and in a closing "osh" (Santosh). */
    private fun letterFor(c: String, u: List<Sound>, i: Int): String {
        if (c != "sh") return consonantSign[c] ?: ""
        val next = u.getOrNull(i + 1)
        val prev = u.getOrNull(i - 1)
        if (next?.c in setOf("t", "th", "n", "p", "k")) return "ष"
        if (prev?.c == "r") {
            // Darshan, Sudarshan keep श.
            val a = u.getOrNull(i + 1)?.v
            val n = u.getOrNull(i + 2)?.c
            return if (a == "a" && n == "n") "श" else "ष"
        }
        if (next == null && prev?.v == "o") return "ष"
        return "श"
    }

    /** n or m before a consonant is written as a dot on top: Sanjay संजय, Champa चंपा. */
    private fun anusvara(c: String, next: String, after: String?): Boolean = when (c) {
        "n" -> next !in setOf("y", "r", "l", "v", "w", "h", "m", "n")
        "m" -> next in setOf("p", "ph", "b", "bh") && after != "r"
        else -> false
    }

    /** Whether two consonants are joined (्) or said with a short a between them, as in names they usually are. */
    private fun needsHalant(c1: String, c2: String): Boolean = when {
        c1 == c2 -> true                                                   // Pallavi, Sajjan
        c2 == "y" -> true                                                  // Divya, Aditya, Shyam
        c2 == "r" -> c1 in setOf("k", "kh", "t", "th", "d", "dh", "p", "ph", "bh", "m", "sh", "s", "j")  // Vikram, Mishra; not Kabra
        c2 == "v" || c2 == "w" -> c1 in setOf("s", "sh", "d", "t", "th", "dh", "j", "k", "n")  // Ashwin, Advait, Tanvi; not Porwal
        c1 == "r" -> true                                                  // Sharmila, Utkarsh
        c1 == "s" || c1 == "sh" || c1 == "ksh" -> true                     // Rashmi, Pushpa, Bhaskar
        c1 == "t" -> c2 in setOf("k", "m", "n", "p", "s")                  // Utkarsh, Ratna, Vatsal
        c1 == "d" -> c2 in setOf("m", "g", "bh", "dh")                     // Padma, Mudgal, Siddharth
        c1 in setOf("k", "p", "g", "b", "kh") -> c2 in setOf("t", "th", "dh")  // Bhakti, Gupta, Mugdha
        c1 == "n" -> c2 in setOf("h", "y")                                 // Kanhaiya
        c1 == "l" -> c2 in setOf("p", "k")                                 // Shilpa, Kalpana
        else -> false                                                      // Sapna, Kamla, Jagmohan
    }

    private fun matra(v: String, isLast: Boolean, long: Boolean): String = when (v) {
        "a" -> if (isLast || long) "ा" else ""
        "aa" -> "ा"
        "i" -> if (isLast) "ी" else "ि"
        "ee", "ii" -> "ी"
        "u" -> if (isLast) "ू" else "ु"
        "oo" -> "ू"
        "e" -> "े"
        "ai" -> "ै"
        "o" -> "ो"
        "au", "ou" -> "ौ"
        "~" -> "ृ"
        else -> ""
    }

    private fun independent(v: String, isLast: Boolean, long: Boolean): String = when (v) {
        "a" -> if (long) "आ" else "अ"
        "aa" -> "आ"
        "i" -> if (isLast) "ई" else "इ"
        "ee", "ii" -> "ई"
        "u" -> if (isLast) "ऊ" else "उ"
        "oo" -> "ऊ"
        "e" -> "ए"
        "ai" -> "ऐ"
        "o" -> "ओ"
        "au", "ou" -> "औ"
        "~" -> "ऋ"
        else -> ""
    }

    // ---------- Words ----------

    private val endings = listOf(
        "kishore" to "किशोर", "narayan" to "नारायण", "chandra" to "चंद्र", "prasad" to "प्रसाद", "kishor" to "किशोर",
        "kumar" to "कुमार", "chand" to "चंद", "endra" to "ेंद्र", "indra" to "ींद्र", "shree" to "श्री",
        "wala" to "वाला", "nath" to "नाथ", "kant" to "कांत", "lata" to "लता", "devi" to "देवी", "shri" to "श्री",
        "diya" to "डिया", "anshu" to "ांशु", "ansh" to "ांश", "akar" to "ाकर", "dia" to "डिया",
        "raj" to "राज", "lal" to "लाल", "wal" to "वाल", "das" to "दास", "ben" to "बेन", "bai" to "बाई", "ani" to "ानी",
    )

    private val titles = setOf("mr", "mrs", "ms", "miss", "shri", "shree", "sri", "shrimati", "smt", "sau", "dr", "adv", "ca", "er", "prof")
    private val junk = setOf(
        "new", "old", "home", "office", "work", "mobile", "mob", "phone", "whatsapp", "wa", "jio", "airtel", "vi",
        "voda", "vodafone", "bsnl", "personal", "number", "no", "other", "second", "landline",
    )
    private val letters = mapOf(
        'a' to "ए", 'b' to "बी", 'c' to "सी", 'd' to "डी", 'e' to "ई", 'f' to "एफ", 'g' to "जी", 'h' to "एच",
        'i' to "आई", 'j' to "जे", 'k' to "के", 'l' to "एल", 'm' to "एम", 'n' to "एन", 'o' to "ओ", 'p' to "पी",
        'q' to "क्यू", 'r' to "आर", 's' to "एस", 't' to "टी", 'u' to "यू", 'v' to "वी", 'w' to "डब्ल्यू",
        'x' to "एक्स", 'y' to "वाई", 'z' to "ज़ेड",
    )

    /** Words for family and respect. A name with one of these gets no extra जी. */
    private val relations = table(
        """
        mama=मामा mami=मामी mamaji=मामाजी mamiji=मामीजी kaka=काका kaki=काकी chacha=चाचा chachi=चाची
        bhaiya=भैया bhaiyya=भैया bhaiyaa=भैया bhai=भाई bhaisaheb=भाईसाहब bhaisahab=भाईसाहब bhabhi=भाभी
        didi=दीदी jiju=जीजू jija=जीजा jijaji=जीजाजी mausi=मौसी masi=मासी mausa=मौसा mosa=मौसा
        nana=नाना nani=नानी dada=दादा dadi=दादी bua=बुआ buaji=बुआजी fufa=फूफा fuva=फूफा phupha=फूफा
        tau=ताऊ tauji=ताऊजी tai=ताई taiji=ताईजी uncle=अंकल aunty=आंटी auntie=आंटी anti=आंटी sir=सर
        madam=मैडम maam=मैडम bhau=भाऊ anna=अन्ना akka=अक्का saheb=साहब sahab=साहब seth=सेठ sa=सा
        bhabhiji=भाभीजी didiji=दीदीजी
        """,
    )

    /** Common names and surnames with the Hindi spelling people use. */
    private val dictionary: Map<String, String> = table(
        """
        aakash=आकाश akash=आकाश aarav=आरव abhay=अभय abhishek=अभिषेक abhinav=अभिनव aditya=आदित्य
        ajay=अजय ajit=अजीत akhil=अखिल akshay=अक्षय alok=आलोक aman=अमन amar=अमर amit=अमित amol=अमोल
        anand=आनंद anil=अनिल ankit=अंकित ankur=अंकुर ankush=अंकुश anoop=अनूप anup=अनूप anuj=अनुज
        arjun=अर्जुन arpit=अर्पित arun=अरुण arvind=अरविंद ashish=आशीष ashok=अशोक ashwin=अश्विन
        atul=अतुल avinash=अविनाश ayush=आयुष balaji=बालाजी bharat=भरत bhavesh=भावेश brijesh=बृजेश
        brij=बृज chandan=चंदन chetan=चेतन darshan=दर्शन deepak=दीपक dev=देव devendra=देवेंद्र
        dharmendra=धर्मेंद्र dhiraj=धीरज dheeraj=धीरज dilip=दिलीप dinesh=दिनेश gajanan=गजानन
        ganesh=गणेश gaurav=गौरव ghanshyam=घनश्याम girish=गिरीश girdhari=गिरधारी gopal=गोपाल
        govind=गोविंद gopi=गोपी hari=हरि harish=हरीश harsh=हर्ष hemant=हेमंत hitesh=हितेश
        jagdish=जगदीश jai=जय jay=जय jayesh=जयेश jignesh=जिग्नेश jitendra=जितेंद्र kailash=कैलाश
        kalpesh=कल्पेश kamal=कमल kamlesh=कमलेश kanha=कान्हा kanhaiya=कन्हैया kapil=कपिल karan=करण
        keshav=केशव kishan=किशन kishor=किशोर kishore=किशोर krishna=कृष्ण kunal=कुणाल kumar=कुमार
        lalit=ललित laxman=लक्ष्मण lakshman=लक्ष्मण madan=मदन madhav=माधव mahendra=महेंद्र
        mahesh=महेश mangal=मंगल manish=मनीष manohar=मनोहर manoj=मनोज mayank=मयंक mitesh=मितेश
        mohan=मोहन mohit=मोहित mukesh=मुकेश murli=मुरली murari=मुरारी naman=नमन nand=नंद
        narayan=नारायण narendra=नरेंद्र naresh=नरेश naveen=नवीन navin=नवीन nikhil=निखिल
        nilesh=नीलेश nishant=निशांत nitesh=नितेश nitin=नितिन om=ओम omprakash=ओमप्रकाश
        pankaj=पंकज paras=पारस parth=पार्थ pawan=पवन pavan=पवन piyush=पीयूष prabhu=प्रभु
        pradeep=प्रदीप prakash=प्रकाश pramod=प्रमोद prasad=प्रसाद prashant=प्रशांत prateek=प्रतीक
        pratik=प्रतीक praveen=प्रवीण pravin=प्रवीण prem=प्रेम puneet=पुनीत radheshyam=राधेश्याम
        rahul=राहुल raj=राज rajat=रजत rajendra=राजेंद्र rajesh=राजेश rajiv=राजीव rajeev=राजीव
        rajkumar=राजकुमार rakesh=राकेश ram=राम ramdev=रामदेव ramesh=रमेश ratan=रतन ravi=रवि
        rishabh=ऋषभ rishi=ऋषि ritesh=रितेश rohan=रोहन rohit=रोहित rushikesh=ऋषिकेश
        hrishikesh=हृषिकेश ruturaj=ऋतुराज sachin=सचिन sagar=सागर sahil=साहिल sameer=समीर samir=समीर
        sampat=संपत sandeep=संदीप sanjay=संजय sanjeev=संजीव santosh=संतोष sarvesh=सर्वेश
        satish=सतीश satya=सत्य satyanarayan=सत्यनारायण saurabh=सौरभ shambhu=शंभु shankar=शंकर
        shekhar=शेखर shiv=शिव shivam=शिवम shrikant=श्रीकांत srikant=श्रीकांत shubham=शुभम
        shyam=श्याम siddharth=सिद्धार्थ srinivas=श्रीनिवास shrinivas=श्रीनिवास sumit=सुमित
        sundar=सुंदर sunil=सुनील suraj=सूरज suresh=सुरेश surya=सूर्य sushil=सुशील tarun=तरुण
        umesh=उमेश utkarsh=उत्कर्ष vaibhav=वैभव varun=वरुण vijay=विजय vikas=विकास vikram=विक्रम
        vinay=विनय vinod=विनोद vipin=विपिन vishal=विशाल vishnu=विष्णु vivek=विवेक yash=यश
        yashwant=यशवंत yogesh=योगेश lalu=लालू raju=राजू babu=बाबू bapu=बापू golu=गोलू monu=मोनू
        chhotu=छोटू pappu=पप्पू bablu=बबलू rinku=रिंकू pinku=पिंकू tinku=टिंकू bittu=बिट्टू
        gyan=ज्ञान shanker=शंकर anshul=अंशुल nayan=नयन raghav=राघव raghu=रघु madhur=मधुर
        aarti=आरती arti=आरती anita=अनीता anjali=अंजलि anju=अंजू anu=अनु archana=अर्चना asha=आशा
        babita=बबिता bhavna=भावना bhawna=भावना bharti=भारती bindu=बिंदु chanda=चंदा deepa=दीपा
        deepika=दीपिका divya=दिव्या garima=गरिमा geeta=गीता gita=गीता hema=हेमा indu=इंदु
        jaya=जया jyoti=ज्योति kajal=काजल kalpana=कल्पना kamla=कमला kamala=कमला kanchan=कंचन
        kavita=कविता kavya=काव्या kiran=किरण komal=कोमल lata=लता laxmi=लक्ष्मी lakshmi=लक्ष्मी
        madhu=मधु mamta=ममता manisha=मनीषा manju=मंजू maya=माया meena=मीना megha=मेघा
        monika=मोनिका nandini=नंदिनी neelam=नीलम neha=नेहा nidhi=निधि nisha=निशा payal=पायल
        pinki=पिंकी pooja=पूजा puja=पूजा poonam=पूनम preeti=प्रीति priti=प्रीति priya=प्रिया
        priyanka=प्रियंका pushpa=पुष्पा radha=राधा rachna=रचना rachana=रचना rani=रानी rashmi=रश्मि
        rekha=रेखा renu=रेणु riddhi=रिद्धि ritu=ऋतु rohini=रोहिणी roshni=रोशनी rupa=रूपा
        rupali=रूपाली sadhana=साधना sakshi=साक्षी sangeeta=संगीता sangita=संगीता sapna=सपना
        sarita=सरिता savita=सविता seema=सीमा sejal=सेजल shalini=शालिनी sharda=शारदा
        sharmila=शर्मिला shikha=शिखा shilpa=शिल्पा shobha=शोभा shraddha=श्रद्धा shweta=श्वेता
        siddhi=सिद्धि simran=सिमरन sindhu=सिंधु sneha=स्नेहा snehal=स्नेहल sonal=सोनल
        sonali=सोनाली sonia=सोनिया sonu=सोनू sudha=सुधा suman=सुमन sunita=सुनीता sushila=सुशीला
        sushma=सुषमा swati=स्वाति tanu=तनु tina=टीना tripti=तृप्ति trupti=तृप्ति uma=उमा
        urmila=उर्मिला usha=उषा vandana=वंदना varsha=वर्षा vidya=विद्या vimla=विमला vimala=विमला
        yamini=यामिनी manu=मनु daya=दया rama=रमा shanti=शांति kanta=कांता shakuntala=शकुंतला
        sarla=सरला sarala=सरला nirmala=निर्मला pramila=प्रमिला kusum=कुसुम saroj=सरोज
        prerna=प्रेरणा aruna=अरुणा jaishree=जयश्री jayshree=जयश्री rajshree=राजश्री
        bhagyashree=भाग्यश्री vaishali=वैशाली ashwini=अश्विनी dipti=दीप्ति deepti=दीप्ति
        apeksha=अपेक्षा pratiksha=प्रतीक्षा sushmita=सुष्मिता smita=स्मिता amita=अमिता
        kirti=कीर्ति keerti=कीर्ति shanta=शांता mohini=मोहिनी
        devi=देवी bai=बाई ben=बेन behen=बहन kumari=कुमारी lal=लाल chand=चंद chandra=चंद्र
        nath=नाथ das=दास dutt=दत्त dhruv=ध्रुव dhruva=ध्रुव hem=हेम neeraj=नीरज niraj=नीरज
        sita=सीता raja=राजा moti=मोती hira=हीरा
        kabra=काबरा jaju=जाजू jajoo=जाजू gagrani=गगरानी bangad=बांगड़ bangar=बांगड़ bajaj=बजाज
        porwal=पोरवाल marda=मर्दा chhaparwal=छापरवाल chaparwal=छापरवाल rathi=राठी daga=डागा
        dhoot=धूत dhut=धूत mantri=मंत्री mantry=मंत्री inani=इनानी innani=इनानी ladha=लढ़ा
        laddha=लड्ढा ladda=लड्डा toshniwal=तोषनीवाल bharadiya=भराड़िया bharadia=भराड़िया
        maheshwari=माहेश्वरी agrawal=अग्रवाल agarwal=अग्रवाल aggarwal=अग्रवाल jain=जैन
        sharma=शर्मा verma=वर्मा gupta=गुप्ता mundra=मूंदड़ा mundada=मूंदड़ा malpani=मालपाणी
        lahoti=लाहोटी somani=सोमानी soni=सोनी biyani=बियाणी baheti=बाहेती zanwar=झंवर
        jhanwar=झंवर jhawar=झंवर kalantri=कलंत्री karwa=करवा bhattad=भट्टड़ bhutada=भूतड़ा
        taparia=तापड़िया tapadia=तापड़िया tapdiya=तापड़िया darak=दरक chandak=चांडक lohiya=लोहिया
        lohia=लोहिया mohta=मोहता bang=बंग attal=अटल asawa=आसावा bihani=बिहानी birla=बिड़ला
        bagri=बागड़ी chitlangia=चितलांगिया devpura=देवपुरा heda=हेडा kankani=कांकाणी kasat=कासट
        khandelwal=खंडेलवाल kothari=कोठारी lakhotia=लखोटिया maloo=मालू mandhana=मंधाना
        mutha=मुथा navandar=नावंदर nawal=नवल partani=परतानी sarda=सारडा sikchi=सिकची
        sodani=सोडाणी bhandari=भंडारी mehta=मेहता shah=शाह patel=पटेल joshi=जोशी
        kulkarni=कुलकर्णी deshpande=देशपांडे patil=पाटिल pawar=पवार jadhav=जाधव shinde=शिंदे
        more=मोरे singh=सिंह yadav=यादव mishra=मिश्रा tiwari=तिवारी pandey=पांडे dubey=दुबे
        trivedi=त्रिवेदी chaturvedi=चतुर्वेदी srivastava=श्रीवास्तव saxena=सक्सेना kapoor=कपूर
        khanna=खन्ना malhotra=मल्होत्रा chopra=चोपड़ा arora=अरोड़ा bansal=बंसल goyal=गोयल
        goel=गोयल garg=गर्ग mittal=मित्तल singhal=सिंघल jindal=जिंदल modi=मोदी desai=देसाई
        thakur=ठाकुर rao=राव reddy=रेड्डी nair=नायर iyer=अय्यर sinha=सिन्हा pathak=पाठक
        bhatt=भट्ट bhat=भट्ट kedia=केडिया rungta=रूंगटा poddar=पोद्दार saraf=सराफ
        dalmia=डालमिया bagaria=बगड़िया jhunjhunwala=झुनझुनवाला bhutra=भूतड़ा rander=रांदड़
        dhanuka=धानुका kela=केला sanghi=संघी malu=मालू bajoria=बजोरिया
        abhijeet=अभिजीत abhijit=अभिजीत ajinkya=अजिंक्य amrit=अमृत anirudh=अनिरुद्ध ankesh=अंकेश anshu=अंशु
        arpan=अर्पण ashutosh=आशुतोष bhupendra=भूपेंद्र chandrakant=चंद्रकांत chirag=चिराग dhaval=धवल
        gautam=गौतम girdhar=गिरधर gyanesh=ज्ञानेश harshvardhan=हर्षवर्धन himanshu=हिमांशु ishaan=ईशान
        ishan=ईशान jatin=जतिन kartik=कार्तिक kaushal=कौशल kuldeep=कुलदीप lokesh=लोकेश mahavir=महावीर
        mahaveer=महावीर manav=मानव mayur=मयूर milind=मिलिंद mridul=मृदुल neel=नील nihal=निहाल nilay=निलय
        nirav=नीरव onkar=ओंकार omkar=ओंकार parag=पराग pranay=प्रणय prithvi=पृथ्वी rajnish=रजनीश
        rakshit=रक्षित ranjeet=रणजीत ranjit=रणजीत rupesh=रूपेश sanket=संकेत sarthak=सार्थक
        shantanu=शांतनु shashank=शशांक shreyas=श्रेयस siddhesh=सिद्धेश subhash=सुभाष sudhir=सुधीर
        sujit=सुजीत sumeet=सुमीत sunny=सनी swapnil=स्वप्निल tanmay=तन्मय tushar=तुषार uday=उदय
        ujjwal=उज्ज्वल vedant=वेदांत vinayak=विनायक vineet=विनीत viraj=विराज vishwas=विश्वास
        bhushan=भूषण aniket=अनिकेत sushant=सुशांत prathamesh=प्रथमेश sanjiv=संजीव shirish=शिरीष
        raghunath=रघुनाथ rameshwar=रामेश्वर jugal=जुगल banwari=बनवारी bhanwar=भंवर mangilal=मांगीलाल
        sohanlal=सोहनलाल chhaganlal=छगनलाल hanuman=हनुमान badri=बद्री govardhan=गोवर्धन
        purushottam=पुरुषोत्तम dwarka=द्वारका kailas=कैलाश
        aditi=अदिति akanksha=आकांक्षा alka=अलका amruta=अमृता amrita=अमृता anushka=अनुष्का aparna=अपर्णा
        chaitali=चैताली chhaya=छाया dimple=डिंपल diksha=दीक्षा disha=दिशा isha=ईशा jagruti=जागृति
        janhavi=जाह्नवी jahnavi=जाह्नवी juhi=जूही kanika=कनिका karishma=करिश्मा ketki=केतकी
        khushboo=खुशबू krutika=कृतिका leela=लीला madhuri=माधुरी manasi=मानसी mansi=मानसी
        minakshi=मीनाक्षी meenakshi=मीनाक्षी mitali=मिताली mrunal=मृणाल namrata=नम्रता nayana=नयना
        neelima=नीलिमा nilima=नीलिमा nupur=नूपुर prachi=प्राची pragati=प्रगति pranali=प्रणाली
        radhika=राधिका rajani=रजनी ruchi=रुचि rucha=ऋचा rutuja=ऋतुजा sarika=सारिका sayali=सायली
        shital=शीतल sheetal=शीतल shruti=श्रुति shubhangi=शुभांगी surbhi=सुरभि sweta=श्वेता tanvi=तन्वी
        tanuja=तनुजा tejal=तेजल ujwala=उज्ज्वला vaishnavi=वैष्णवी vrinda=वृंदा sunanda=सुनंदा
        chandni=चांदनी dipika=दीपिका bhakti=भक्ति shakti=शक्ति vibha=विभा prabha=प्रभा jamuna=जमुना
        yamuna=यमुना kesar=केसर parvati=पार्वती kaushalya=कौशल्या sumitra=सुमित्रा kaveri=कावेरी
        bhanwari=भंवरी chanchal=चंचल gaurang=गौरांग
        kasliwal=कासलीवाल agiwal=अगीवाल nyati=न्याती mundhra=मूंदड़ा bhansali=भंसाली sethia=सेठिया
        surana=सुराणा chordia=चोरड़िया golchha=गोलछा dugar=दूगड़ bothra=बोथरा nahata=नाहटा lodha=लोढ़ा
        bafna=बाफना sanghvi=संघवी parakh=पारख ostwal=ओस्तवाल kankaria=कांकरिया rathod=राठौड़
        rathore=राठौड़ chouhan=चौहान chauhan=चौहान todi=तोदी gadia=गाड़िया gadiya=गाड़िया kalani=कलानी
        maniyar=मनियार ajmera=अजमेरा khatod=खटोड़ malani=मालानी damani=दमानी jakhotia=जाखोटिया
        totla=तोतला chaudhary=चौधरी chaudhari=चौधरी choudhary=चौधरी tripathi=त्रिपाठी upadhyay=उपाध्याय
        dixit=दीक्षित dwivedi=द्विवेदी awasthi=अवस्थी shukla=शुक्ला bhargava=भार्गव vyas=व्यास
        purohit=पुरोहित rawat=रावत negi=नेगी bisht=बिष्ट solanki=सोलंकी parmar=परमार gehlot=गहलोत
        sisodia=सिसोदिया shekhawat=शेखावत bhati=भाटी tanwar=तंवर gokhale=गोखले apte=आपटे kale=काले
        shri=श्री shree=श्री dhar=धर lavanya=लावण्या aarush=आरुष atharv=अथर्व ridhima=रिद्धिमा
        rudra=रुद्र kabir=कबीर kashvi=काश्वी darsh=दर्श chetna=चेतना ratna=रत्ना tanisha=तनीषा
        pankhuri=पंखुड़ी goenka=गोयनका khetan=खेतान khaitan=खेतान jalan=जालान tulsyan=तुलस्यान
        murarka=मुरारका kejriwal=केजरीवाल sultania=सुल्तानिया bagla=बागला harlalka=हरलालका dinkar=दिनकर ganga=गंगा
        bhosale=भोसले gaikwad=गायकवाड़ deshmukh=देशमुख kadam=कदम chavan=चव्हाण sawant=सावंत naik=नाइक
        """,
    )

    private fun table(text: String): Map<String, String> =
        text.split(Regex("""\s+""")).filter { '=' in it }.associate { it.substringBefore('=') to it.substringAfter('=') }
}
