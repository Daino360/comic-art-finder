package io.github.daino360.comicart.ui.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.daino360.comicart.R
import io.github.daino360.comicart.container
import io.github.daino360.comicart.model.ExchangeRates
import io.github.daino360.comicart.model.search.LinkOutSources
import io.github.daino360.comicart.model.search.LinkOutWarning
import io.github.daino360.comicart.model.search.SavedSearch
import io.github.daino360.comicart.model.search.SortOrder
import io.github.daino360.comicart.ui.common.ListingCard
import io.github.daino360.comicart.ui.format.Labels

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(onOpen: (String) -> Unit, onFavourites: () -> Unit) {
    val context = LocalContext.current
    val container = context.container
    val vm: SearchViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                SearchViewModel(container.listings, container.savedSearches, container.searchEngine, container.dataset.rates)
            }
        },
    )
    val state by vm.state.collectAsStateWithLifecycle()
    val focus = LocalFocusManager.current
    val dataset = container.dataset
    val hiddenKeys by container.hidden.keys.collectAsStateWithLifecycle()

    var showSuggestions by remember { mutableStateOf(false) }
    var showFilters by remember { mutableStateOf(false) }
    var showSaved by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }

    Scaffold(topBar = { TopAppBar(
        title = { Text(stringResource(R.string.listings_title)) },
        actions = {
            TextButton(onClick = onFavourites) { Text(stringResource(R.string.favourites)) }
            if (hiddenKeys.isNotEmpty()) {
                TextButton(onClick = { container.hidden.clear() }) { Text(stringResource(R.string.unhide_all)) }
            }
        },
    ) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            dataset.bannerRes?.let { Banner(stringResource(it)) }

            OutlinedTextField(
                value = state.query,
                onValueChange = { vm.setQuery(it); showSuggestions = true },
                placeholder = { Text(stringResource(R.string.search_hint)) },
                singleLine = true,
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        TextButton(onClick = { vm.setQuery(""); showSuggestions = false }) {
                            Text(stringResource(R.string.search_clear))
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { showSuggestions = false; focus.clearFocus() }),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            )

            Toolbar(
                filterCount = state.filter.activeCount,
                sort = state.sort,
                onFilters = { showFilters = true },
                onSort = vm::setSort,
                onSave = { showSaveDialog = true },
                onSaved = { showSaved = true },
            )

            val suggestions = state.suggestions.filter { !it.text.equals(state.query.trim(), ignoreCase = true) }
            if (showSuggestions && suggestions.isNotEmpty()) {
                Surface(tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                    Column {
                        suggestions.forEach { s ->
                            Text(
                                "${s.text}  ·  ${stringResource(Labels.kind(s.kind))}",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { vm.setQuery(s.text); showSuggestions = false; focus.clearFocus() }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                            )
                        }
                    }
                }
            }

            if (state.loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else {
                Results(state, dataset.ratesNoteRes, dataset.rates, onOpen) { vm.setQuery(it) }
            }
        }
    }

    if (showFilters) {
        FilterSheet(
            initial = state.filter,
            facets = state.facets,
            onApply = { vm.setFilter(it); showFilters = false },
            onDismiss = { showFilters = false },
        )
    }
    if (showSaved) {
        SavedSheet(state.saved, onApply = { vm.apply(it); showSaved = false }, onDelete = vm::delete, onDismiss = { showSaved = false })
    }
    if (showSaveDialog) {
        val allListings = stringResource(R.string.saved_search_summary_all)
        SaveDialog(
            defaultName = state.query.ifBlank { allListings },
            onSave = { vm.saveCurrent(it); showSaveDialog = false },
            onDismiss = { showSaveDialog = false },
        )
    }
}

@Composable
private fun Toolbar(
    filterCount: Int,
    sort: SortOrder,
    onFilters: () -> Unit,
    onSort: (SortOrder) -> Unit,
    onSave: () -> Unit,
    onSaved: () -> Unit,
) {
    var sortOpen by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AssistChip(
            onClick = onFilters,
            label = {
                Text(if (filterCount == 0) stringResource(R.string.filters) else stringResource(R.string.filters_count, filterCount))
            },
        )
        Box {
            AssistChip(onClick = { sortOpen = true }, label = { Text(stringResource(R.string.sort, stringResource(Labels.sort(sort)))) })
            DropdownMenu(expanded = sortOpen, onDismissRequest = { sortOpen = false }) {
                SortOrder.entries.forEach { o ->
                    DropdownMenuItem(text = { Text(stringResource(Labels.sort(o))) }, onClick = { onSort(o); sortOpen = false })
                }
            }
        }
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AssistChip(onClick = onSave, label = { Text(stringResource(R.string.save_search)) })
        AssistChip(onClick = onSaved, label = { Text(stringResource(R.string.saved_searches)) })
    }
}

@Composable
private fun Results(state: SearchUiState, ratesNoteRes: Int?, rates: ExchangeRates?, onOpen: (String) -> Unit, onQuery: (String) -> Unit) {
    val result = state.result ?: return
    val hasRates = rates != null
    val displayCurrency = state.filter.currency
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (result.usedTypoTolerance) {
            item { Text(stringResource(R.string.typo_note), style = MaterialTheme.typography.bodyMedium) }
        }
        result.didYouMean?.let { suggestion ->
            if (!suggestion.equals(state.query.trim(), ignoreCase = true)) {
                item {
                    TextButton(onClick = { onQuery(suggestion) }) { Text(stringResource(R.string.did_you_mean, suggestion)) }
                }
            }
        }
        item {
            Column {
                Text(pluralStringResource(R.plurals.listing_count, result.total, result.total), style = MaterialTheme.typography.labelLarge)
                val priceFilterSet = state.filter.minPrice != null || state.filter.maxPrice != null
                if (!hasRates && priceFilterSet) {
                    Text(stringResource(R.string.rates_unavailable), style = MaterialTheme.typography.bodySmall)
                }
                ratesNoteRes?.let { Text(stringResource(it), style = MaterialTheme.typography.bodySmall) }
            }
        }
        if (result.total == 0) {
            item {
                Text(
                    stringResource(if (state.catalogueSize == 0) R.string.empty_live else R.string.no_results),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        if (result.ebay.isNotEmpty()) {
            item {
                Column {
                    Text(stringResource(R.string.section_ebay), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.section_ebay_note), style = MaterialTheme.typography.bodySmall)
                }
            }
            items(result.ebay, key = { "e-" + it.id }) { ListingCard(it, rates, displayCurrency, Modifier.clickable { onOpen(it.id) }) }
        }
        if (result.others.isNotEmpty()) {
            if (result.ebay.isNotEmpty()) {
                item { Text(stringResource(R.string.section_others), style = MaterialTheme.typography.titleMedium) }
            }
            items(result.others, key = { "o-" + it.id }) {
                ListingCard(it, rates, displayCurrency, Modifier.clickable { onOpen(it.id) })
            }
        }
        item { LinkOutSection(state.query) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LinkOutSection(query: String) {
    val uri = LocalUriHandler.current
    Column {
        HorizontalDivider()
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.linkout_title), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.linkout_note), style = MaterialTheme.typography.bodySmall)
        LinkOutSources.all.groupBy { it.region }.forEach { (region, sources) ->
            Spacer(Modifier.height(12.dp))
            Text(stringResource(Labels.region(region)), style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                sources.forEach { s ->
                    val label = if (s.supportsSearch || query.isBlank()) s.name else stringResource(R.string.linkout_section_only, s.name)
                    OutlinedButton(onClick = { runCatching { uri.openUri(s.urlFor(query)) } }) { Text(label) }
                }
            }
            sources.filter { it.warning == LinkOutWarning.PROVENANCE_RISK }.forEach {
                Text(
                    "⚠ " + stringResource(R.string.linkout_warning_provenance, it.name),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SavedSheet(saved: List<SavedSearch>, onApply: (SavedSearch) -> Unit, onDelete: (SavedSearch) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(16.dp)) {
            Text(stringResource(R.string.saved_searches_title), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            if (saved.isEmpty()) {
                Text(stringResource(R.string.saved_searches_empty))
            }
            saved.forEach { s ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(
                        Modifier
                            .weight(1f)
                            .clickable { onApply(s) }
                            .padding(vertical = 8.dp),
                    ) {
                        Text(s.name, style = MaterialTheme.typography.bodyLarge)
                        val details = listOfNotNull(
                            s.query.ifBlank { null },
                            if (s.filter.activeCount > 0) stringResource(R.string.filters_count, s.filter.activeCount) else null,
                            stringResource(Labels.sort(s.sort)),
                        ).joinToString(" · ")
                        Text(details, style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { onDelete(s) }) { Text(stringResource(R.string.delete)) }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SaveDialog(defaultName: String, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(defaultName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.save_search)) },
        text = {
            OutlinedTextField(value = name, onValueChange = { name = it }, singleLine = true, label = { Text(stringResource(R.string.save_search_name)) })
        },
        confirmButton = {
            TextButton(onClick = { onSave(name) }, enabled = name.isNotBlank()) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun Banner(text: String) {
    Surface(color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth()) {
        Text(text, modifier = Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodyMedium)
    }
}
