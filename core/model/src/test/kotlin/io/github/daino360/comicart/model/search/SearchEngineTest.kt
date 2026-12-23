package io.github.daino360.comicart.model.search

import io.github.daino360.comicart.model.search.Fixtures.NOW
import io.github.daino360.comicart.model.search.Fixtures.aliases
import io.github.daino360.comicart.model.search.Fixtures.listing
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SearchEngineTest {
    private val engine = SearchEngine(aliases)
    private val catalogue = listOf(
        listing("moebius", artists = listOf("Moebius"), comic = "Blueberry"),
        listing("herge", artists = listOf("Hergé"), characters = listOf("Tintin")),
        listing("topo", characters = listOf("Topolino"), comic = "Topolino"),
        listing("mickey", characters = listOf("Mickey Mouse")),
        listing("ebay1", artists = listOf("Moebius"), source = SearchEngine.EBAY_SOURCE_ID),
        listing("other", artists = listOf("Someone Else"), title = "Untitled page"),
    )

    private fun ids(q: String) = engine.search(catalogue, q, ListingFilter(), SortOrder.NEWEST, null, NOW)
        .let { r -> (r.ebay + r.others).map { it.id }.toSet() }

    @Test fun aliasFindsPenName() {
        assertEquals(setOf("moebius", "ebay1"), ids("Jean Giraud"))
        assertEquals(setOf("moebius", "ebay1"), ids("moebius"))
    }

    @Test fun aliasAcrossLanguages() {
        assertEquals(setOf("topo", "mickey"), ids("Topolino"))
        assertEquals(setOf("topo", "mickey"), ids("mickey mouse"))
    }

    @Test fun accentsAndCaseIgnored() {
        assertEquals(setOf("herge"), ids("HERGE"))
        assertEquals(setOf("herge"), ids("hergé"))
    }

    @Test fun prefixOfLastWordMatches() {
        assertEquals(setOf("moebius", "ebay1"), ids("moeb"))
        assertEquals(setOf("herge"), ids("tint"))
    }

    @Test fun typoToleranceWithDidYouMean() {
        val r = engine.search(catalogue, "moebuis", ListingFilter(), SortOrder.NEWEST, null, NOW)
        assertTrue(r.usedTypoTolerance)
        assertEquals("Moebius", r.didYouMean)
        assertEquals(setOf("moebius", "ebay1"), (r.ebay + r.others).map { it.id }.toSet())
    }

    @Test fun exactMatchDoesNotUseTypoTolerance() {
        val r = engine.search(catalogue, "moebius", ListingFilter(), SortOrder.NEWEST, null, NOW)
        assertFalse(r.usedTypoTolerance)
        assertNull(r.didYouMean)
    }

    @Test fun shortWordsAreNotFuzzy() {
        // "tin" is 3 letters: no typo tolerance, but it is a prefix of "tintin".
        assertEquals(setOf("herge"), ids("tin"))
        assertEquals(emptySet(), ids("xyz"))
    }

    @Test fun ebayIsAlwaysInItsOwnSection() {
        val r = engine.search(catalogue, "", ListingFilter(), SortOrder.NEWEST, null, NOW)
        assertEquals(listOf("ebay1"), r.ebay.map { it.id })
        assertTrue(r.others.none { it.source.id == SearchEngine.EBAY_SOURCE_ID })
        assertEquals(catalogue.size, r.total)
    }

    @Test fun emptyQueryReturnsEverything() {
        assertEquals(catalogue.map { it.id }.toSet(), ids("  "))
    }

    @Test fun noResults() {
        assertEquals(emptySet(), ids("Nonexistent Artist Name"))
    }

    @Test fun suggestionsFromDictionaryAndCatalogue() {
        val s = engine.suggest(catalogue, "topo").map { it.text }
        assertTrue("Topolino" in s, s.toString())
        val s2 = engine.suggest(catalogue, "blue").map { it.text }
        assertTrue("Blueberry" in s2, s2.toString())
        assertTrue(engine.suggest(catalogue, "m").isEmpty())
    }

    @Test fun suggestionsTolerateTypos() {
        val s = engine.suggest(catalogue, "moebuis").map { it.text }
        assertTrue("Moebius" in s, s.toString())
    }

    @Test fun bundledDictionaryLoads() {
        val d = AliasDictionary.bundled()
        assertTrue(d.groups.size > 20)
        assertTrue(d.exact("jean giraud").any { it.canonical == "Moebius" })
        assertTrue(d.exact("topolino").any { it.canonical == "Mickey Mouse" })
    }
}
