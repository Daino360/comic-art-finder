package io.github.daino360.comicart.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.daino360.comicart.R
import io.github.daino360.comicart.container
import io.github.daino360.comicart.model.search.LinkOutSource
import io.github.daino360.comicart.model.search.LinkOutSources
import io.github.daino360.comicart.ui.common.AlternativeNames
import io.github.daino360.comicart.ui.format.Labels

/**
 * The sellers we researched, grouped by region, with what we found out about each one.
 * Nothing here is fetched from the sellers: the buttons only open their websites.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectoryScreen(initialQuery: String, onBack: () -> Unit) {
    var query by rememberSaveable { mutableStateOf(initialQuery) }
    val grouped = LinkOutSources.all.groupBy { it.region }
    val engine = LocalContext.current.container.searchEngine
    val alternatives = remember(query) { engine.alternativeNames(query) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.directory_title)) },
                navigationIcon = { TextButton(onClick = onBack) { Text(stringResource(R.string.back)) } },
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.directory_intro), style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text(stringResource(R.string.directory_search_hint)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (alternatives.isNotEmpty()) AlternativeNames(alternatives) { query = it }
                    Text(
                        stringResource(R.string.directory_count, LinkOutSources.all.size),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
            grouped.forEach { (region, sources) ->
                item(key = "region-" + region.name) {
                    Text(stringResource(Labels.region(region)), style = MaterialTheme.typography.titleMedium)
                }
                items(sources, key = { it.id }) { SellerCard(it, query) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SellerCard(seller: LinkOutSource, query: String) {
    val uri = LocalUriHandler.current
    val q = query.trim()
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(seller.name, style = MaterialTheme.typography.titleMedium)
            val kind = stringResource(Labels.kind(seller.kind))
            val country = seller.country
            Text(
                if (country == null) kind else stringResource(R.string.kind_and_country, kind, Labels.country(country)),
                style = MaterialTheme.typography.labelMedium,
            )
            Text(seller.about, style = MaterialTheme.typography.bodyMedium)
            val warning = seller.warning
            if (warning != null) {
                Text(
                    "⚠ " + stringResource(Labels.warning(warning), seller.name),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { runCatching { uri.openUri(seller.sectionUrl) } }) {
                    Text(stringResource(R.string.directory_open))
                }
                if (seller.supportsSearch && q.isNotEmpty()) {
                    Button(onClick = { runCatching { uri.openUri(seller.urlFor(q)) } }) {
                        Text(stringResource(R.string.directory_search_for, q))
                    }
                }
            }
        }
    }
}
