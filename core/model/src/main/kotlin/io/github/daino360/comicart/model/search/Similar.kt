package io.github.daino360.comicart.model.search

import io.github.daino360.comicart.model.Listing

/** Pieces sharing an artist (3 points), comic or series (2) or character (1), best first. */
fun similarTo(target: Listing, all: List<Listing>, limit: Int = 5): List<Listing> {
    fun key(s: String) = s.trim().lowercase()
    fun artists(l: Listing) = l.artists.map { key(it.name) }.toSet()
    fun comics(l: Listing) = listOfNotNull(l.comicTitle, l.series).map(::key).toSet()
    fun characters(l: Listing) = l.characters.map(::key).toSet()
    fun score(l: Listing): Int =
        (if (artists(l).any { it in artists(target) }) 3 else 0) +
            (if (comics(l).any { it in comics(target) }) 2 else 0) +
            (if (characters(l).any { it in characters(target) }) 1 else 0)
    return all.filter { it.id != target.id }
        .map { it to score(it) }
        .filter { it.second > 0 }
        .sortedByDescending { it.second }
        .take(limit)
        .map { it.first }
}
