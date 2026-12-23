package io.github.daino360.comicart.ui.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.daino360.comicart.R
import io.github.daino360.comicart.container
import io.github.daino360.comicart.model.Listing
import io.github.daino360.comicart.model.TriState
import io.github.daino360.comicart.model.search.similarTo
import io.github.daino360.comicart.ui.common.ListingCard
import io.github.daino360.comicart.ui.format.Formatters
import io.github.daino360.comicart.ui.format.Labels

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(id: String, onOpen: (String) -> Unit, onBack: () -> Unit) {
    val container = LocalContext.current.container
    val flow = remember { container.listings.observeListings() }
    val all by flow.collectAsStateWithLifecycle(emptyList<Listing>())
    val listing = all.firstOrNull { it.id == id }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_title)) },
                navigationIcon = { TextButton(onClick = onBack) { Text(stringResource(R.string.back)) } },
            )
        },
    ) { padding ->
        if (listing == null) return@Scaffold
        val uri = LocalUriHandler.current
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(listing.title, style = MaterialTheme.typography.titleLarge)
            Gallery(listing.images)
            FavouriteSection(listing.id)
            Fields(listing)

            Text(stringResource(R.string.trust_title), style = MaterialTheme.typography.titleMedium)
            val safety = listing.safety
            if (safety == null) {
                Text(stringResource(R.string.no_checks))
            } else {
                safety.checksPassed.forEach { Text("✓ $it") }
                safety.warnings.forEach { Text("⚠ $it", color = MaterialTheme.colorScheme.error) }
            }
            Text(stringResource(R.string.buyer_note), style = MaterialTheme.typography.bodySmall)
            Text(stringResource(R.string.last_checked, Formatters.dateTime(listing.lastCheckedEpochMs)))

            Button(onClick = { runCatching { uri.openUri(listing.url) } }) { Text(stringResource(R.string.view_on_site)) }
            OutlinedButton(onClick = { container.hidden.hideListing(listing.id); onBack() }) {
                Text(stringResource(R.string.hide_listing))
            }
            OutlinedButton(onClick = { container.hidden.hideSource(listing.source.id); onBack() }) {
                Text(stringResource(R.string.hide_source, listing.source.name))
            }

            val similar = similarTo(listing, all)
            if (similar.isNotEmpty()) {
                Text(stringResource(R.string.similar_title), style = MaterialTheme.typography.titleMedium)
                similar.forEach { ListingCard(it, container.dataset.rates, null, Modifier.clickable { onOpen(it.id) }) }
            }
        }
    }
}

@Composable
private fun Fields(l: Listing) {
    val unknown = stringResource(R.string.unknown)

    @Composable
    fun row(label: Int, value: Any?) {
        Text(stringResource(label) + ": " + (value?.toString()?.ifBlank { null } ?: unknown))
    }

    @Composable
    fun yesNo(t: TriState): String? = when (t) {
        TriState.YES -> stringResource(R.string.yes)
        TriState.NO -> stringResource(R.string.no)
        TriState.UNKNOWN -> null
    }

    row(R.string.f_artists, l.artists.map { it.name }.distinct().joinToString())
    row(R.string.f_characters, l.characters.joinToString())
    row(R.string.f_comic, l.comicTitle)
    row(R.string.f_series, l.series)
    row(R.string.f_issue, l.issue)
    row(R.string.f_page, l.pageNumber)
    row(R.string.f_publisher, l.publisher)
    row(R.string.f_country, l.country?.let { Labels.country(it) })
    row(R.string.f_language, l.language?.let { Labels.language(it) })
    row(R.string.f_publication_year, l.publicationYear)
    row(R.string.f_artwork_year, l.artworkYear)
    row(R.string.f_type, Labels.type(l.artworkType)?.let { stringResource(it) })
    row(R.string.f_colour, Labels.colour(l.colour)?.let { stringResource(it) })
    row(R.string.f_technique, l.technique)
    row(R.string.f_dimensions, l.dimensions?.let { "${it.width} × ${it.height} ${it.unit.name.lowercase()}" })
    row(R.string.f_signed, yesNo(l.signed))
    row(R.string.f_certificate, yesNo(l.certificate))
    row(R.string.f_price, l.price?.let(Formatters::money))
    row(R.string.f_sale, Labels.sale(l.saleFormat)?.let { stringResource(it) })
    row(R.string.f_auction_end, l.auctionEndEpochMs?.let(Formatters::dateTime))
    row(R.string.f_source, l.source.name)
}
