package io.github.daino360.comicart.model.search

import io.github.daino360.comicart.model.ArtworkType
import io.github.daino360.comicart.model.ColourMode
import io.github.daino360.comicart.model.ExchangeRates
import io.github.daino360.comicart.model.Listing
import io.github.daino360.comicart.model.Money
import io.github.daino360.comicart.model.SaleFormat
import io.github.daino360.comicart.model.TriState
import kotlinx.serialization.Serializable
import java.math.BigDecimal

/**
 * All filters are optional and combine with AND. Within one multi-choice filter (e.g. types) the
 * choices combine with OR. An empty set means "any".
 *
 * Listings whose value is unknown never match a filter that is set (we do not guess): e.g. with
 * "signed only", a listing with signed = unknown is hidden.
 */
@Serializable
data class ListingFilter(
    /** Price range in [currency]; listings are converted with the current rates. */
    val minPrice: String? = null,
    val maxPrice: String? = null,
    val currency: String = "EUR",
    val types: Set<ArtworkType> = emptySet(),
    val colours: Set<ColourMode> = emptySet(),
    val minPublicationYear: Int? = null,
    val maxPublicationYear: Int? = null,
    val languages: Set<String> = emptySet(),
    val countries: Set<String> = emptySet(),
    val publishers: Set<String> = emptySet(),
    val signedOnly: Boolean = false,
    val certificateOnly: Boolean = false,
    val saleFormats: Set<SaleFormat> = emptySet(),
    /** Only auctions ending within this many hours from now. */
    val endingWithinHours: Int? = null,
    val sources: Set<String> = emptySet(),
) {
    val isEmpty: Boolean get() = this == ListingFilter(currency = currency)

    /** Number of filters that are set (for the "Filters (3)" button). */
    val activeCount: Int
        get() = listOf(
            minPrice != null || maxPrice != null, types.isNotEmpty(), colours.isNotEmpty(),
            minPublicationYear != null || maxPublicationYear != null, languages.isNotEmpty(),
            countries.isNotEmpty(), publishers.isNotEmpty(), signedOnly, certificateOnly,
            saleFormats.isNotEmpty(), endingWithinHours != null, sources.isNotEmpty(),
        ).count { it }

    fun matches(l: Listing, rates: ExchangeRates?, nowEpochMs: Long): Boolean {
        if (types.isNotEmpty() && l.artworkType !in types) return false
        if (colours.isNotEmpty() && l.colour !in colours) return false
        if (minPublicationYear != null && (l.publicationYear ?: return false) < minPublicationYear) return false
        if (maxPublicationYear != null && (l.publicationYear ?: return false) > maxPublicationYear) return false
        if (languages.isNotEmpty() && l.language !in languages) return false
        if (countries.isNotEmpty() && l.country !in countries) return false
        if (publishers.isNotEmpty() && publishers.none { it.equals(l.publisher, ignoreCase = true) }) return false
        if (signedOnly && l.signed != TriState.YES) return false
        if (certificateOnly && l.certificate != TriState.YES) return false
        if (saleFormats.isNotEmpty() && l.saleFormat !in saleFormats) return false
        if (sources.isNotEmpty() && l.source.id !in sources) return false
        if (endingWithinHours != null) {
            if (l.saleFormat != SaleFormat.AUCTION) return false
            val end = l.auctionEndEpochMs ?: return false
            if (end < nowEpochMs || end > nowEpochMs + endingWithinHours * 3_600_000L) return false
        }
        if (minPrice != null || maxPrice != null) {
            val price = priceIn(l, currency, rates) ?: return false
            if (minPrice != null && price.amount < BigDecimal(minPrice)) return false
            if (maxPrice != null && price.amount > BigDecimal(maxPrice)) return false
        }
        return true
    }

    companion object {
        /** The listing's price in [currency], or null if it has no price or no rate is available. */
        fun priceIn(l: Listing, currency: String, rates: ExchangeRates?): Money? {
            val p = l.price ?: return null
            if (p.currency == currency) return p
            return rates?.convert(p, currency)
        }
    }
}
