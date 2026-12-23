package io.github.daino360.comicart.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.daino360.comicart.R
import io.github.daino360.comicart.container
import io.github.daino360.comicart.dataset.Dataset
import io.github.daino360.comicart.model.Listing
import io.github.daino360.comicart.ui.format.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingListScreen() {
    val context = LocalContext.current
    val vm: ListingListViewModel = viewModel(
        factory = viewModelFactory { initializer { ListingListViewModel(context.container.listings) } },
    )
    val bannerRes = remember { Dataset(context).bannerRes }
    val listings by vm.listings.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text(stringResource(R.string.listings_title)) }) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (bannerRes != null) SampleBanner(stringResource(bannerRes))
            val items = listings
            when {
                items == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                items.isEmpty() -> Text(
                    stringResource(R.string.empty_live),
                    modifier = Modifier.padding(24.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Text(
                            pluralStringResource(R.plurals.listing_count, items.size, items.size),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    items(items, key = { it.id }) { ListingCard(it) }
                }
            }
        }
    }
}

@Composable
private fun SampleBanner(text: String) {
    Surface(color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth()) {
        Text(
            text,
            modifier = Modifier.padding(12.dp),
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun ListingCard(listing: Listing) {
    val context = LocalContext.current
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(listing.title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            val artists = listing.artists.joinToString { it.name }.ifBlank { stringResource(R.string.unknown) }
            Text(stringResource(R.string.by_artists, artists), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                listOfNotNull(
                    Formatters.saleFormat(context, listing.saleFormat),
                    Formatters.artworkType(context, listing.artworkType),
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                listing.price?.let(Formatters::money) ?: stringResource(R.string.price_not_stated),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            listing.auctionEndEpochMs?.let {
                Text(stringResource(R.string.ends_at, Formatters.dateTime(it)), style = MaterialTheme.typography.bodySmall)
            }
            Text(stringResource(R.string.source_label, listing.source.name), style = MaterialTheme.typography.labelSmall)
        }
    }
}
