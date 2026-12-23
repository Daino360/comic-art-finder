package io.github.daino360.comicart.model.search

import io.github.daino360.comicart.model.search.Fixtures.NOW
import io.github.daino360.comicart.model.search.Fixtures.aliases
import io.github.daino360.comicart.model.search.Fixtures.listing
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** Searching by a similar name: other spellings, sound-alikes, part of a name, pen names. */
class FuzzySearchTest {
    private val engine = SearchEngine(aliases)
    private val catalogue = listOf(
        listing("kirby", artists = listOf("Jack Kirby")),
        listing("frazetta", artists = listOf("Frank Frazetta")),
        listing("cavazzano", artists = listOf("Giorgio Cavazzano")),
        listing("giraud-page", artists = listOf("Jean Giraud")),
        listing("moebius", artists = listOf("Moebius")),
        listing("herge", artists = listOf("Hergé")),
        listing("other", artists = listOf("Someone Else")),
    )

    private fun search(q: String) = engine.search(catalogue, q, ListingFilter(), SortOrder.NEWEST, null, NOW)
    private fun ids(q: String) = search(q).listings.map { it.id }.toSet()

    private val moebiusPieces = setOf("giraud-page", "moebius")

    @Test fun ligaturesAndSpecialLettersAreNormalised() {
        assertEquals("moebius", Text.normalize("Mœbius"))
        assertEquals("strasse", Text.normalize("Straße"))
        assertEquals("herge", Text.normalize("Hergé"))
        assertEquals(moebiusPieces, ids("Mœbius"))
        assertFalse(search("Mœbius").usedTypoTolerance)
    }

    @Test fun partOfAnAliasNameFindsTheGroup() {
        // "Giraud" alone finds pieces credited to Moebius, because Jean Giraud is Moebius.
        assertEquals(moebiusPieces, ids("giraud"))
        assertFalse(search("giraud").usedTypoTolerance)
    }

    @Test fun shortCommonWordsDoNotExpandAliases() {
        assertTrue(aliases.containing("man").isEmpty())
        assertTrue(aliases.containing("jea").isEmpty())
        assertTrue(aliases.containing("mouse").any { it.canonical == "Mickey Mouse" })
    }

    @Test fun otherSpellingOfAnAliasIsFound() {
        assertEquals(moebiusPieces, ids("mobius"))
        assertTrue(search("mobius").usedTypoTolerance)
        assertEquals("Moebius", search("mobius").didYouMean)
    }

    @Test fun soundAlikeNeedsMoreThanOneEditButStillFinds() {
        // "girod" is two edits from "giraud" but sounds the same.
        assertEquals(moebiusPieces, ids("girod"))
    }

    @Test fun slipInAnyNameIsFound() {
        assertEquals(setOf("kirby"), ids("kirbi"))
        assertEquals(setOf("kirby"), ids("kerby"))
        assertEquals(setOf("cavazzano"), ids("cavazano"))
        assertEquals(setOf("frazetta"), ids("frazzeta"))
    }

    @Test fun slipInAWordStillBeingTyped() {
        assertEquals(setOf("frazetta"), ids("frazat"))
    }

    @Test fun unrelatedNamesStayOut() {
        assertEquals(emptySet(), ids("zzzzzz"))
        assertFalse("kirby" in ids("mobius"))
        assertFalse("other" in ids("mobius"))
        assertFalse(Fuzzy.isSimilar("tintin", "tomtom"))
        assertFalse(Fuzzy.isSimilar("kirby", "herge"))
        assertFalse(Fuzzy.isSimilar("abc", "abd"))
        assertTrue(Fuzzy.isSimilar("girod", "giraud"))
    }

    @Test fun phoneticKeys() {
        assertEquals("mbs", Phonetic.key("moebius"))
        assertEquals(Phonetic.key("moebius"), Phonetic.key("mobius"))
        assertEquals(Phonetic.key("Mœbius"), Phonetic.key("mobius"))
        assertEquals(Phonetic.key("kirby"), Phonetic.key("kirbi"))
        assertEquals(Phonetic.key("frazetta"), Phonetic.key("frazzeta"))
        assertEquals(Phonetic.key("giraud"), Phonetic.key("girod"))
        assertNotEquals(Phonetic.key("herge"), Phonetic.key("berge"))
    }

    @Test fun suggestionsFindSoundAlikes() {
        assertTrue("Jack Kirby" in engine.suggest(catalogue, "kirbi").map { it.text })
    }

    @Test fun alternativeNamesForTheSellersSearch() {
        assertEquals(listOf("Moebius", "Jean Giraud", "Gir"), engine.alternativeNames("mobius"))
        assertEquals(listOf("Jean Giraud", "Gir"), engine.alternativeNames("moebius"))
        assertEquals(listOf("Moebius", "Jean Giraud", "Gir"), engine.alternativeNames("giraud"))
        assertEquals(listOf("Topolino", "Mickey").sorted(), engine.alternativeNames("mickey mouse").sorted())
        assertEquals(1, engine.alternativeNames("moebius", limit = 1).size)
        assertTrue(engine.alternativeNames("").isEmpty())
        assertTrue(engine.alternativeNames("zzzzzz").isEmpty())
    }
}
