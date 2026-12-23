package io.github.daino360.comicart.model.search

import java.text.Normalizer

/** Text normalisation used everywhere in search: lower case, no accents, only letters/digits. */
object Text {
    private val marks = Regex("\\p{M}+")
    private val nonWord = Regex("[^\\p{L}\\p{N}]+")

    fun normalize(s: String): String =
        Normalizer.normalize(s, Normalizer.Form.NFD)
            .replace(marks, "")
            .lowercase()
            // Letters that accent-stripping does not reduce: "Mœbius" must equal "Moebius".
            .replace("œ", "oe")
            .replace("æ", "ae")
            .replace("ß", "ss")
            .replace("ø", "o")
            .replace("đ", "d")
            .replace("ł", "l")
            .replace("ı", "i")
            .replace(nonWord, " ")
            .trim()

    fun tokens(s: String): List<String> = normalize(s).split(' ').filter { it.isNotEmpty() }
}

/**
 * A rough "how does it sound" key, so that spellings of the same name in different languages or with a
 * slip of the pen get the same key: Moebius/Mobius, Kirby/Kirbi, Frazetta/Frazzeta, Giraud/Girod.
 * It keeps the first letter and the consonants, treats look-alike consonants as one (c/k/q, s/z, v/w),
 * and ignores vowels, "h" and repeated letters. It is deliberately coarse: it is only ever used together
 * with a limit on how different the spellings may be (see [Fuzzy.isSimilar]).
 */
object Phonetic {
    private const val VOWELS = "aeiouy"

    fun key(word: String): String {
        val w = Text.normalize(word).replace(" ", "").replace("ph", "f").replace("ck", "k")
        val out = StringBuilder()
        for (i in w.indices) {
            val c = when (val ch = w[i]) {
                'c' -> if (i + 1 < w.length && w[i + 1] in "eiy") 's' else 'k'
                'q', 'x' -> 'k'
                'w' -> 'v'
                'z' -> 's'
                else -> ch
            }
            if (i > 0 && (c in VOWELS || c == 'h')) continue
            if (out.isNotEmpty() && out.last() == c) continue
            out.append(c)
        }
        return out.toString()
    }
}

/** Typo tolerance: optimal-string-alignment (Damerau-Levenshtein) distance. */
object Fuzzy {
    fun distance(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        val d = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) d[i][0] = i
        for (j in 0..b.length) d[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                var v = minOf(d[i - 1][j] + 1, d[i][j - 1] + 1, d[i - 1][j - 1] + cost)
                if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) v = minOf(v, d[i - 2][j - 2] + 1)
                d[i][j] = v
            }
        }
        return d[a.length][b.length]
    }

    /** Allowed typos for a search term: none up to 3 letters, 1 up to 7, then 2. */
    fun allowedTypos(term: String): Int = when {
        term.length <= 3 -> 0
        term.length <= 7 -> 1
        else -> 2
    }

    fun isClose(term: String, candidate: String): Boolean {
        val max = allowedTypos(term)
        if (max == 0) return false
        if (kotlin.math.abs(term.length - candidate.length) > max) return false
        return distance(term, candidate) <= max
    }

    /**
     * Close by spelling ([isClose]), or a sound-alike: both words have at least 4 letters, differ in length
     * by at most 2, have the same [Phonetic.key] (3+ characters), and are at most 3 edits apart.
     */
    fun isSimilar(term: String, candidate: String): Boolean {
        if (isClose(term, candidate)) return true
        if (term.length < 4 || candidate.length < 4) return false
        if (kotlin.math.abs(term.length - candidate.length) > 2) return false
        val key = Phonetic.key(term)
        return key.length >= 3 && key == Phonetic.key(candidate) && distance(term, candidate) <= 3
    }
}
