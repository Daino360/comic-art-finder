package io.github.daino360.comicart.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.daino360.comicart.R
import io.github.daino360.comicart.model.ArtworkType
import io.github.daino360.comicart.model.ColourMode
import io.github.daino360.comicart.model.SaleFormat
import io.github.daino360.comicart.model.search.ListingFilter
import io.github.daino360.comicart.ui.format.Labels
import java.math.BigDecimal

val FILTER_CURRENCIES = listOf("EUR", "USD", "GBP", "CHF", "JPY")
private val ENDING_HOURS = listOf(3, 24, 72, 168)

private fun <T> Set<T>.toggle(v: T): Set<T> = if (v in this) this - v else this + v

/** Keeps only digits and one decimal point; returns null for blank. */
private fun cleanNumber(s: String): String? {
    val t = s.trim().replace(',', '.')
    if (t.isEmpty()) return null
    return t.takeIf { runCatching { BigDecimal(it) }.isSuccess && !it.startsWith("-") }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSheet(initial: ListingFilter, facets: Facets, onApply: (ListingFilter) -> Unit, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var f by remember { mutableStateOf(initial) }
    var minText by remember { mutableStateOf(initial.minPrice.orEmpty()) }
    var maxText by remember { mutableStateOf(initial.maxPrice.orEmpty()) }
    var yearFrom by remember { mutableStateOf(initial.minPublicationYear?.toString().orEmpty()) }
    var yearTo by remember { mutableStateOf(initial.maxPublicationYear?.toString().orEmpty()) }

    fun build(): ListingFilter = f.copy(
        minPrice = cleanNumber(minText),
        maxPrice = cleanNumber(maxText),
        minPublicationYear = yearFrom.trim().toIntOrNull(),
        maxPublicationYear = yearTo.trim().toIntOrNull(),
    )

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding(),
        ) {
            Text(stringResource(R.string.filters_title), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.filter_unknown_note), style = MaterialTheme.typography.bodySmall)

            Section(stringResource(R.string.filter_price))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = minText, onValueChange = { minText = it }, singleLine = true,
                    label = { Text(stringResource(R.string.filter_price_min)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = maxText, onValueChange = { maxText = it }, singleLine = true,
                    label = { Text(stringResource(R.string.filter_price_max)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                )
            }
            Text(stringResource(R.string.filter_currency), style = MaterialTheme.typography.labelMedium)
            Chips(FILTER_CURRENCIES, { it }, { it == f.currency }) { f = f.copy(currency = it) }

            Section(stringResource(R.string.filter_type))
            Chips(ArtworkType.entries.filter { it != ArtworkType.UNKNOWN }, { stringResource(Labels.type(it)!!) }, { it in f.types }) {
                f = f.copy(types = f.types.toggle(it))
            }

            Section(stringResource(R.string.filter_colour))
            Chips(ColourMode.entries.filter { it != ColourMode.UNKNOWN }, { stringResource(Labels.colour(it)!!) }, { it in f.colours }) {
                f = f.copy(colours = f.colours.toggle(it))
            }

            Section(stringResource(R.string.filter_sale_format))
            Chips(SaleFormat.entries.filter { it != SaleFormat.UNKNOWN }, { stringResource(Labels.sale(it)!!) }, { it in f.saleFormats }) {
                f = f.copy(saleFormats = f.saleFormats.toggle(it))
            }

            Section(stringResource(R.string.filter_ending))
            val endingOptions: List<Int?> = listOf(null) + ENDING_HOURS
            Chips(
                endingOptions,
                { h ->
                    when {
                        h == null -> stringResource(R.string.filter_ending_any)
                        h < 24 -> pluralStringResource(R.plurals.hours, h, h)
                        else -> pluralStringResource(R.plurals.days, h / 24, h / 24)
                    }
                },
                { it == f.endingWithinHours },
            ) { f = f.copy(endingWithinHours = it) }

            Section(stringResource(R.string.filter_year))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = yearFrom, onValueChange = { yearFrom = it.filter(Char::isDigit).take(4) }, singleLine = true,
                    label = { Text(stringResource(R.string.filter_year_from)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = yearTo, onValueChange = { yearTo = it.filter(Char::isDigit).take(4) }, singleLine = true,
                    label = { Text(stringResource(R.string.filter_year_to)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
            }

            Section(stringResource(R.string.filter_language))
            FacetChips(facets.languages, { Labels.language(it) }, f.languages) { f = f.copy(languages = f.languages.toggle(it)) }

            Section(stringResource(R.string.filter_country))
            FacetChips(facets.countries, { Labels.country(it) }, f.countries) { f = f.copy(countries = f.countries.toggle(it)) }

            Section(stringResource(R.string.filter_publisher))
            FacetChips(facets.publishers, { it }, f.publishers) { f = f.copy(publishers = f.publishers.toggle(it)) }

            Section(stringResource(R.string.filter_source))
            FacetChips(facets.sources.map { it.first }, { id -> facets.sources.first { it.first == id }.second }, f.sources) {
                f = f.copy(sources = f.sources.toggle(it))
            }

            Spacer(Modifier.height(8.dp))
            SwitchRow(stringResource(R.string.filter_signed), f.signedOnly) { f = f.copy(signedOnly = it) }
            SwitchRow(stringResource(R.string.filter_certificate), f.certificateOnly) { f = f.copy(certificateOnly = it) }

            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        f = ListingFilter(currency = f.currency)
                        minText = ""; maxText = ""; yearFrom = ""; yearTo = ""
                    },
                    modifier = Modifier.weight(1f),
                ) { Text(stringResource(R.string.filter_reset)) }
                Button(onClick = { onApply(build()) }, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.filter_apply))
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Section(title: String) {
    Spacer(Modifier.height(16.dp))
    Text(title, style = MaterialTheme.typography.titleSmall)
    Spacer(Modifier.height(4.dp))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> Chips(options: List<T>, label: @Composable (T) -> String, selected: (T) -> Boolean, onClick: (T) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { o ->
            FilterChip(selected = selected(o), onClick = { onClick(o) }, label = { Text(label(o)) })
        }
    }
}

@Composable
private fun FacetChips(options: List<String>, label: (String) -> String, selected: Set<String>, onClick: (String) -> Unit) {
    // Keep chosen values visible even if they are no longer present in the data.
    val all = (options + selected).distinct()
    if (all.isEmpty()) {
        Text(stringResource(R.string.filter_none_available), style = MaterialTheme.typography.bodySmall)
    } else {
        Chips(all, { label(it) }, { it in selected }, onClick)
    }
}

@Composable
private fun SwitchRow(text: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
