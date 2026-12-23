package io.github.daino360.comicart.model.search

import io.github.daino360.comicart.model.ArtworkType
import io.github.daino360.comicart.model.ColourMode
import io.github.daino360.comicart.model.Money
import io.github.daino360.comicart.model.SaleFormat
import io.github.daino360.comicart.model.TriState
import io.github.daino360.comicart.model.search.Fixtures.HOUR
import io.github.daino360.comicart.model.search.Fixtures.NOW
import io.github.daino360.comicart.model.search.Fixtures.listing
import io.github.daino360.comicart.model.search.Fixtures.rates
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ListingFilterTest {
    private fun ListingFilter.ok(l: io.github.daino360.comicart.model.Listing) = matches(l, rates, NOW)

    @Test fun emptyFilterMatchesEverything() {
        assertTrue(ListingFilter().ok(listing("a")))
        assertTrue(ListingFilter().isEmpty)
        assertEquals(0, ListingFilter().activeCount)
    }

    @Test fun typesAreOrWithinTheFilter() {
        val f = ListingFilter(types = setOf(ArtworkType.COVER, ArtworkType.SPLASH))
        assertTrue(f.ok(listing("c", type = ArtworkType.COVER)))
        assertTrue(f.ok(listing("s", type = ArtworkType.SPLASH)))
        assertFalse(f.ok(listing("i", type = ArtworkType.INTERIOR_PAGE)))
        assertFalse(f.ok(listing("u", type = ArtworkType.UNKNOWN)))
    }

    @Test fun colour() {
        val f = ListingFilter(colours = setOf(ColourMode.BLACK_AND_WHITE))
        assertTrue(f.ok(listing("bw", colour = ColourMode.BLACK_AND_WHITE)))
        assertFalse(f.ok(listing("c", colour = ColourMode.COLOUR)))
    }

    @Test fun unknownNeverMatchesSignedOrCertificate() {
        val signed = ListingFilter(signedOnly = true)
        assertTrue(signed.ok(listing("y", signed = TriState.YES)))
        assertFalse(signed.ok(listing("n", signed = TriState.NO)))
        assertFalse(signed.ok(listing("u", signed = TriState.UNKNOWN)))
        val coa = ListingFilter(certificateOnly = true)
        assertTrue(coa.ok(listing("y", certificate = TriState.YES)))
        assertFalse(coa.ok(listing("u")))
    }

    @Test fun priceRangeConvertsCurrencies() {
        val usd = listing("usd", price = Money.of("1100", "USD")) // = 1000.00 EUR
        assertTrue(ListingFilter(maxPrice = "1000", currency = "EUR").ok(usd))
        assertFalse(ListingFilter(maxPrice = "999.99", currency = "EUR").ok(usd))
        assertTrue(ListingFilter(minPrice = "1000", currency = "EUR").ok(usd))
        assertFalse(ListingFilter(minPrice = "1000.01", currency = "EUR").ok(usd))
        assertTrue(ListingFilter(minPrice = "1100", maxPrice = "1100", currency = "USD").ok(usd))
    }

    @Test fun priceFilterExcludesUnpricedAndUnconvertible() {
        val f = ListingFilter(maxPrice = "1000000", currency = "EUR")
        assertFalse(f.ok(listing("none")))
        assertFalse(f.ok(listing("sek", price = Money.of("10", "SEK")))) // no SEK rate
        assertFalse(ListingFilter(maxPrice = "10", currency = "USD").matches(listing("eur", price = Money.of("1", "EUR")), null, NOW))
    }

    @Test fun endingSoon() {
        val f = ListingFilter(endingWithinHours = 24)
        assertTrue(f.ok(listing("soon", sale = SaleFormat.AUCTION, endsAt = NOW + 2 * HOUR)))
        assertFalse(f.ok(listing("later", sale = SaleFormat.AUCTION, endsAt = NOW + 48 * HOUR)))
        assertFalse(f.ok(listing("ended", sale = SaleFormat.AUCTION, endsAt = NOW - HOUR)))
        assertFalse(f.ok(listing("noEnd", sale = SaleFormat.AUCTION)))
        assertFalse(f.ok(listing("fixed", sale = SaleFormat.FIXED_PRICE, endsAt = NOW + HOUR)))
    }

    @Test fun publicationYearRangeExcludesUnknownYear() {
        val f = ListingFilter(minPublicationYear = 1970, maxPublicationYear = 1979)
        assertTrue(f.ok(listing("78", year = 1978)))
        assertFalse(f.ok(listing("85", year = 1985)))
        assertFalse(f.ok(listing("65", year = 1965)))
        assertFalse(f.ok(listing("unknown")))
    }

    @Test fun languageCountryPublisherSource() {
        val l = listing("x", language = "it", country = "IT", publisher = "Bonelli", source = "s1")
        assertTrue(ListingFilter(languages = setOf("it")).ok(l))
        assertFalse(ListingFilter(languages = setOf("fr")).ok(l))
        assertTrue(ListingFilter(countries = setOf("IT", "FR")).ok(l))
        assertTrue(ListingFilter(publishers = setOf("bonelli")).ok(l))
        assertFalse(ListingFilter(publishers = setOf("Marvel")).ok(l))
        assertTrue(ListingFilter(sources = setOf("s1")).ok(l))
        assertFalse(ListingFilter(sources = setOf("s2")).ok(l))
    }

    @Test fun filtersCombineWithAnd() {
        val f = ListingFilter(types = setOf(ArtworkType.COVER), signedOnly = true, saleFormats = setOf(SaleFormat.FIXED_PRICE))
        assertTrue(f.ok(listing("all", type = ArtworkType.COVER, signed = TriState.YES, sale = SaleFormat.FIXED_PRICE)))
        assertFalse(f.ok(listing("notSigned", type = ArtworkType.COVER, signed = TriState.NO, sale = SaleFormat.FIXED_PRICE)))
        assertFalse(f.ok(listing("auction", type = ArtworkType.COVER, signed = TriState.YES, sale = SaleFormat.AUCTION)))
        assertEquals(3, f.activeCount)
    }
}
