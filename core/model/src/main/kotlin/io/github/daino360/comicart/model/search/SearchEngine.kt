package io.github.daino360.comicart.model.search

import io.github.daino360.comicart.model.ExchangeRates
import io.github.daino360.comicart.model.Listing
import io.github.daino360.comicart.model.SaleFormat
import kotlinx.serialization.Serializable

@Serializable
enum class SortOrder { NEWEST, PRICE_LOW_HIGH, PRICE_HIGH_LOW, ENDING_SOON }

@Serializable
data class SavedSearch(
    val id: String,
    val name: String,
    val query: String = "",
    val filter: ListingFilter = ListingFilter(),
    val sort: SortOrder = SortOrder.NEWEST,
)

data class SearchResult(
    /** eBay listings: shown in their own section, never mixed with other sources (eBay licence). */
    val ebay: List<Listing>,
    val others: List<Listing>,
    /** True when nothing matched exactly and results come from typo tolerance. */
    val usedTypoTolerance: Boolean,
    /** A dictionary name close to the query, offered as "Did you mean …?". */
    val didYouMean: String?,
) {
    val total: Int get() = ebay.size + others.size
}

data class Suggestion(val text: String, val kind: NameKind)

/**
 * In-memory search over the locally cached catalogue. Searches artists, characters, comic
 * title, series, publisher and title. Aliases (e.g. "Moebius" = "Jean Giraud") are expanded,
 * and if nothing matches exactly, small typos are tolerated.
 */
class SearchEngine(private val aliases: AliasDictionary) {

    private class Doc(val listing: Listing, val tokens: Set<String>, val names: Set<String>)

    private fun index(l: Listing): Doc {
        val names = buildList {
            addAll(l.artists.map { it.name }); addAll(l.characters)
            l.comicTitle?.let(::add); l.series?.let(::add); l.publisher?.let(::add)
        }.map(Text::normalize).filter { it.isNotEmpty() }.toSet()
        val tokens = (names.flatMap { it.split(' ') } + Text.tokens(l.title)).filter { it.isNotEmpty() }.toSet()
        return Doc(l, tokens, names)
    }

    /** Alternatives for the query: the query itself plus every name of each alias group it matches. */
    private fun alternatives(normalizedQuery: String, groups: List<AliasGroup>): List<List<String>> =
        (listOf(normalizedQuery) + groups.flatMap { g -> g.allNames.map(Text::normalize) })
            .distinct()
            .map { it.split(' ').filter(String::isNotEmpty) }
            .filter { it.isNotEmpty() }

    private fun termMatches(term: String, isLast: Boolean, tokens: Set<String>, fuzzy: Boolean): Boolean =
        tokens.any { tok ->
            tok == term ||
                (isLast && term.length >= 2 && tok.startsWith(term)) ||
                (fuzzy && Fuzzy.isClose(term, tok))
        }

    private fun docMatches(doc: Doc, alts: List<List<String>>, fuzzy: Boolean): Boolean =
        alts.any { terms -> terms.withIndex().all { (i, t) -> termMatches(t, i == terms.lastIndex, doc.tokens, fuzzy) } }

    fun search(
        listings: List<Listing>,
        query: String,
        filter: ListingFilter,
        sort: SortOrder,
        rates: ExchangeRates?,
        nowEpochMs: Long,
    ): SearchResult {
        val filtered = listings.filter { filter.matches(it, rates, nowEpochMs) }
        val q = Text.normalize(query)
        var usedTypos = false
        var didYouMean: String? = null
        val matched = if (q.isEmpty()) filtered else {
            val docs = filtered.map(::index)
            val exactAlts = alternatives(q, aliases.exact(q))
            val exact = docs.filter { docMatches(it, exactAlts, fuzzy = false) }
            if (exact.isNotEmpty()) exact.map { it.listing } else {
                usedTypos = true
                val close = aliases.close(q)
                didYouMean = close.firstOrNull()?.canonical
                val fuzzyAlts = alternatives(q, close)
                docs.filter { docMatches(it, fuzzyAlts, fuzzy = true) }.map { it.listing }
            }
        }
        val sorted = sort(matched, sort, filter.currency, rates, nowEpochMs)
        val (ebay, others) = sorted.partition { it.source.id == EBAY_SOURCE_ID }
        return SearchResult(ebay, others, usedTypos && matched.isNotEmpty(), didYouMean)
    }

    /** Autocomplete from the alias dictionary and from names present in the catalogue. */
    fun suggest(listings: List<Listing>, prefix: String, limit: Int = 8): List<Suggestion> {
        val p = Text.normalize(prefix)
        if (p.length < 2) return emptyList()
        val candidates = LinkedHashMap<String, Suggestion>()
        fun offer(name: String, kind: NameKind) {
            val key = Text.normalize(name)
            if (key.isNotEmpty() && key !in candidates) candidates[key] = Suggestion(name, kind)
        }
        aliases.groups.forEach { g -> g.allNames.forEach { offer(it, g.kind) } }
        listings.forEach { l ->
            l.artists.forEach { offer(it.name, NameKind.ARTIST) }
            l.characters.forEach { offer(it, NameKind.CHARACTER) }
            l.comicTitle?.let { offer(it, NameKind.COMIC) }
            l.series?.let { offer(it, NameKind.COMIC) }
        }
        val all = candidates.entries
        val starts = all.filter { (k, _) -> k.startsWith(p) || k.split(' ').any { it.startsWith(p) } }
        val result = if (starts.isNotEmpty()) starts else all.filter { (k, _) -> k.split(' ').any { Fuzzy.isClose(p, it) } }
        return result.sortedBy { it.key.length }.take(limit).map { it.value }
    }

    companion object {
        const val EBAY_SOURCE_ID = "ebay"

        fun sort(
            items: List<Listing>,
            order: SortOrder,
            currency: String,
            rates: ExchangeRates?,
            nowEpochMs: Long,
        ): List<Listing> = when (order) {
            SortOrder.NEWEST -> items.sortedByDescending { it.firstSeenEpochMs }
            SortOrder.PRICE_LOW_HIGH, SortOrder.PRICE_HIGH_LOW -> {
                // Unpriced / unconvertible listings always go last, in both directions.
                val (priced, unpriced) = items.map { it to ListingFilter.priceIn(it, currency, rates) }
                    .partition { it.second != null }
                val ordered = priced.sortedBy { it.second!!.amount }.let {
                    if (order == SortOrder.PRICE_HIGH_LOW) it.reversed() else it
                }
                (ordered + unpriced).map { it.first }
            }
            SortOrder.ENDING_SOON -> {
                val (running, rest) = items.partition {
                    it.saleFormat == SaleFormat.AUCTION && (it.auctionEndEpochMs ?: -1L) >= nowEpochMs
                }
                running.sortedBy { it.auctionEndEpochMs } + rest.sortedByDescending { it.firstSeenEpochMs }
            }
        }
    }
}
