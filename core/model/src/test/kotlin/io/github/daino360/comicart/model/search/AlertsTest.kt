package io.github.daino360.comicart.model.search

import kotlin.test.Test
import kotlin.test.assertEquals

class AlertsTest {
    @Test
    fun followedListingIsReportedOnce() {
        val engine = SearchEngine(AliasDictionary.bundled())
        val listing = Fixtures.listing("a", artists = listOf("Moebius"))
        fun run(notified: Set<String>) =
            alerts(engine, listOf(listing), setOf("Moebius"), emptyList(), emptySet(), notified, null, Fixtures.NOW)
        assertEquals(listOf(listing), run(emptySet()).newListings)
        assertEquals(emptyList(), run(setOf("new:a")).newListings)
    }
}
