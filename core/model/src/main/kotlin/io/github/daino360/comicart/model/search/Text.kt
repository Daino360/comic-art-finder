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
            .replace(nonWord, " ")
            .trim()

    fun tokens(s: String): List<String> = normalize(s).split(' ').filter { it.isNotEmpty() }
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
}
