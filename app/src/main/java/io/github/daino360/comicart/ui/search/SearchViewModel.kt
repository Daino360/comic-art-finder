package io.github.daino360.comicart.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.daino360.comicart.data.ListingRepository
import io.github.daino360.comicart.data.SavedSearchRepository
import io.github.daino360.comicart.model.ExchangeRates
import io.github.daino360.comicart.model.Listing
import io.github.daino360.comicart.model.search.ListingFilter
import io.github.daino360.comicart.model.search.SavedSearch
import io.github.daino360.comicart.model.search.SearchEngine
import io.github.daino360.comicart.model.search.SearchResult
import io.github.daino360.comicart.model.search.SortOrder
import io.github.daino360.comicart.model.search.Suggestion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

/** Values present in the catalogue, offered as filter choices. */
data class Facets(
    val languages: List<String> = emptyList(),
    val countries: List<String> = emptyList(),
    val publishers: List<String> = emptyList(),
    val sources: List<Pair<String, String>> = emptyList(),
)

data class SearchUiState(
    val loading: Boolean = true,
    val catalogueSize: Int = 0,
    val query: String = "",
    val filter: ListingFilter = ListingFilter(),
    val sort: SortOrder = SortOrder.NEWEST,
    val result: SearchResult? = null,
    val suggestions: List<Suggestion> = emptyList(),
    /** Other names for the query, to try on sellers' sites. */
    val alternatives: List<String> = emptyList(),
    val saved: List<SavedSearch> = emptyList(),
    val facets: Facets = Facets(),
)

class SearchViewModel(
    private val listings: ListingRepository,
    private val savedSearches: SavedSearchRepository,
    private val engine: SearchEngine,
    private val rates: ExchangeRates?,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(ListingFilter())
    private val sort = MutableStateFlow(SortOrder.NEWEST)
    private val catalogue = MutableStateFlow<List<Listing>?>(null)

    val state: StateFlow<SearchUiState> =
        combine(catalogue, query, filter, sort, savedSearches.observe()) { items, q, f, s, saved ->
            if (items == null) {
                SearchUiState(loading = true, query = q, filter = f, sort = s, saved = saved)
            } else {
                SearchUiState(
                    loading = false,
                    catalogueSize = items.size,
                    query = q,
                    filter = f,
                    sort = s,
                    result = engine.search(items, q, f, s, rates, System.currentTimeMillis()),
                    suggestions = engine.suggest(items, q),
                    alternatives = engine.alternativeNames(q),
                    saved = saved,
                    facets = facets(items),
                )
            }
        }.flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchUiState())

    init {
        viewModelScope.launch {
            listings.refreshBuiltIn()
            listings.observeListings().collect { catalogue.value = it }
        }
    }

    fun setQuery(q: String) { query.value = q }
    fun setFilter(f: ListingFilter) { filter.value = f }
    fun setSort(s: SortOrder) { sort.value = s }

    fun saveCurrent(name: String) {
        val s = SavedSearch(UUID.randomUUID().toString(), name.trim(), query.value, filter.value, sort.value)
        viewModelScope.launch { savedSearches.save(s) }
    }

    fun apply(s: SavedSearch) {
        query.value = s.query
        filter.value = s.filter
        sort.value = s.sort
    }

    fun delete(s: SavedSearch) {
        viewModelScope.launch { savedSearches.delete(s.id) }
    }

    private fun facets(items: List<Listing>) = Facets(
        languages = items.mapNotNull { it.language }.distinct().sorted(),
        countries = items.mapNotNull { it.country }.distinct().sorted(),
        publishers = items.mapNotNull { it.publisher }.distinct().sortedBy { it.lowercase() },
        sources = items.map { it.source.id to it.source.name }.distinct().sortedBy { it.second.lowercase() },
    )
}
