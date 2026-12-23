package io.github.daino360.comicart.model.search

import io.github.daino360.comicart.model.Money
import io.github.daino360.comicart.model.SaleFormat
import io.github.daino360.comicart.model.search.Fixtures.HOUR
import io.github.daino360.comicart.model.search.Fixtures.NOW
import io.github.daino360.comicart.model.search.Fixtures.listing
import io.github.daino360.comicart.model.search.Fixtures.rates
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SortTest {
    private val items = listOf(
        listing("eur900", price = Money.of("900", "EUR"), firstSeen = NOW - 3 * HOUR),
        listing("usd1100", price = Money.of("1100", "USD"), firstSeen = NOW - 1 * HOUR), // 1000 EUR
        listing("jpy16000", price = Money(16000, "JPY"), firstSeen = NOW - 2 * HOUR), // 100 EUR
        listing("none", firstSeen = NOW),
        listing("sek", price = Money.of("1", "SEK"), firstSeen = NOW - 4 * HOUR), // no rate
    )

    private fun sorted(o: SortOrder) = SearchEngine.sort(items, o, "EUR", rates, NOW).map { it.id }

    @Test fun priceLowToHighAcrossCurrenciesUnpricedLast() {
        val r = sorted(SortOrder.PRICE_LOW_HIGH)
        assertEquals(listOf("jpy16000", "eur900", "usd1100"), r.take(3))
        assertEquals(setOf("none", "sek"), r.drop(3).toSet())
    }

    @Test fun priceHighToLowUnpricedStillLast() {
        val r = sorted(SortOrder.PRICE_HIGH_LOW)
        assertEquals(listOf("usd1100", "eur900", "jpy16000"), r.take(3))
        assertEquals(setOf("none", "sek"), r.drop(3).toSet())
    }

    @Test fun newestFirst() {
        assertEquals(listOf("none", "usd1100", "jpy16000", "eur900", "sek"), sorted(SortOrder.NEWEST))
    }

    @Test fun endingSoonPutsRunningAuctionsFirst() {
        val list = listOf(
            listing("fixed", sale = SaleFormat.FIXED_PRICE, firstSeen = NOW),
            listing("late", sale = SaleFormat.AUCTION, endsAt = NOW + 50 * HOUR),
            listing("soon", sale = SaleFormat.AUCTION, endsAt = NOW + 1 * HOUR),
            listing("ended", sale = SaleFormat.AUCTION, endsAt = NOW - 1 * HOUR, firstSeen = NOW - HOUR),
        )
        val r = SearchEngine.sort(list, SortOrder.ENDING_SOON, "EUR", rates, NOW).map { it.id }
        assertEquals(listOf("soon", "late"), r.take(2))
        assertEquals(setOf("fixed", "ended"), r.drop(2).toSet())
    }
}

class LinkOutTest {
    @Test fun queryIsUrlEncoded() {
        val hakes = LinkOutSources.all.first { it.id == "hakes" }
        assertEquals("https://www.hakes.com/search?search=Jean+Giraud", hakes.urlFor("Jean Giraud"))
        assertEquals("https://www.hakes.com/search?search=Herg%C3%A9", hakes.urlFor(" Hergé "))
        assertEquals("https://www.hakes.com/search?search=a%26b%3Dc", hakes.urlFor("a&b=c"))
    }

    @Test fun sitesWithoutSearchOpenTheirSection() {
        val drouot = LinkOutSources.all.first { it.id == "drouot" }
        assertEquals(drouot.sectionUrl, drouot.urlFor("Moebius"))
    }

    @Test fun emptyQueryOpensSection() {
        val hakes = LinkOutSources.all.first { it.id == "hakes" }
        assertEquals(hakes.sectionUrl, hakes.urlFor("  "))
    }

    @Test fun everySellerHasADescriptionAndAValidCountry() {
        LinkOutSources.all.forEach {
            assertTrue(it.about.length >= 40, "${it.id}: description too short")
            val c = it.country
            assertTrue(c == null || Regex("[A-Z]{2}").matches(c), "${it.id}: country must be an ISO code")
        }
    }

    @Test fun riskyPlacesCarryAWarning() {
        assertEquals(LinkOutWarning.FAKES_COMMON, LinkOutSources.all.first { it.id == "ebay-web" }.warning)
        assertEquals(LinkOutWarning.PROVENANCE_RISK, LinkOutSources.all.first { it.id == "mandarake" }.warning)
        assertEquals(LinkOutWarning.PRINTS_MIXED_IN, LinkOutSources.all.first { it.id == "catawiki" }.warning)
    }

    @Test fun excludedSourcesAreNotListed() {
        // Tier C in SOURCES.md: never offered to the user.
        val text = LinkOutSources.all.joinToString { it.sectionUrl + (it.searchUrl ?: "") }
        listOf("auctions.yahoo.co.jp", "etsy.com", "todocoleccion").forEach { assertTrue(it !in text, it) }
    }

    @Test fun catalogueIsWellFormed() {
        val all = LinkOutSources.all
        assertEquals(all.size, all.map { it.id }.toSet().size)
        all.forEach {
            assertTrue(it.sectionUrl.startsWith("http"), it.id)
            it.searchUrl?.let { u -> assertTrue(u.startsWith("https://") && "{q}" in u, it.id) }
        }
    }
}
