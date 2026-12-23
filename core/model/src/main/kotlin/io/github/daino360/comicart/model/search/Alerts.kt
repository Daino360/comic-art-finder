package io.github.daino360.comicart.model.search

import io.github.daino360.comicart.model.ExchangeRates
import io.github.daino360.comicart.model.Listing
import io.github.daino360.comicart.model.SaleFormat

data class Alerts(val newListings: List<Listing>, val endingSoon: List<Listing>)

private const val DAY_MS = 86_400_000L

/**
 * What to notify about. New: matches a followed name or saved search and was not notified before.
 * Ending soon: a followed or favourite auction ending within 24 hours.
 */
fun alerts(
    engine: SearchEngine,
    listings: List<Listing>,
    follows: Set<String>,
    saved: List<SavedSearch>,
    favourites: Set<String>,
    notified: Set<String>,
    rates: ExchangeRates?,
    now: Long,
): Alerts {
    fun matches(query: String, filter: ListingFilter): List<Listing> {
        val r = engine.search(listings, query, filter, SortOrder.NEWEST, rates, now)
        return if (r.usedTypoTolerance) emptyList() else r.ebay + r.others
    }
    val followed = (follows.flatMap { matches(it, ListingFilter()) } + saved.flatMap { matches(it.query, it.filter) })
        .distinctBy { it.id }
        .filter { it.saleFormat != SaleFormat.SOLD }
    val ending = (followed + listings.filter { it.id in favourites }).distinctBy { it.id }.filter {
        val end = it.auctionEndEpochMs
        end != null && end > now && end - now <= DAY_MS && "auction:${it.id}" !in notified
    }
    return Alerts(followed.filter { "new:${it.id}" !in notified }, ending)
}
