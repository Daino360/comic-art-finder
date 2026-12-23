package io.github.daino360.comicart.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.daino360.comicart.R
import io.github.daino360.comicart.model.ExchangeRates
import io.github.daino360.comicart.model.Listing
import io.github.daino360.comicart.ui.format.Formatters

/**
 * Summary card for one listing, with its first image. [displayCurrency]: if set and different from the
 * listing's currency, an approximate converted price is shown too (only when a rate exists).
 */
@Composable
fun ListingCard(listing: Listing, rates: ExchangeRates?, displayCurrency: String?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Card(modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Thumbnail(listing.images.firstOrNull())
            Column(Modifier.weight(1f)) {
                Text(listing.title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                val unknown = stringResource(R.string.unknown)
                val artists = listing.artists.map { it.name }.distinct().joinToString().ifBlank { unknown }
                Text(stringResource(R.string.by_artists, artists), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                val meta = listOfNotNull(
                    Formatters.saleFormat(context, listing.saleFormat),
                    Formatters.artworkType(context, listing.artworkType),
                ).joinToString(" · ")
                if (meta.isNotEmpty()) Text(meta, style = MaterialTheme.typography.bodySmall)
                val price = listing.price
                Text(
                    price?.let(Formatters::money) ?: stringResource(R.string.price_not_stated),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                if (price != null && displayCurrency != null && displayCurrency != price.currency) {
                    rates?.convert(price, displayCurrency)?.let {
                        Text(stringResource(R.string.converted_price, Formatters.money(it)), style = MaterialTheme.typography.bodySmall)
                    }
                }
                listing.auctionEndEpochMs?.let {
                    Text(stringResource(R.string.ends_at, Formatters.dateTime(it)), style = MaterialTheme.typography.bodySmall)
                }
                Text(stringResource(R.string.source_label, listing.source.name), style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
