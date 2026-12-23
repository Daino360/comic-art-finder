package io.github.daino360.comicart.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ListingJsonTest {
    @Test fun missingFieldsDecodeAsUnknown() {
        val text = """
            [{"id":"x:1","title":"T","source":{"id":"x","name":"X","tier":"SAMPLE"},
              "url":"https://example.com/1","firstSeenEpochMs":1,"lastCheckedEpochMs":2}]
        """.trimIndent()
        val l = ListingJson.decodeList(text).single()
        assertEquals(ArtworkType.UNKNOWN, l.artworkType)
        assertEquals(ColourMode.UNKNOWN, l.colour)
        assertEquals(TriState.UNKNOWN, l.signed)
        assertEquals(SaleFormat.UNKNOWN, l.saleFormat)
        assertNull(l.price)
        assertNull(l.publicationYear)
    }

    @Test fun roundTrip() {
        val l = Listing(
            id = "x:2", title = "T", artists = listOf(ArtistCredit("A", ArtistRole.INKER)),
            price = Money.of("10.50", "EUR"), source = SourceRef("x", "X", SourceTier.SAMPLE),
            url = "https://example.com/2", firstSeenEpochMs = 1, lastCheckedEpochMs = 2, isSample = true,
        )
        assertEquals(l, ListingJson.decode(ListingJson.encode(l)))
    }
}
