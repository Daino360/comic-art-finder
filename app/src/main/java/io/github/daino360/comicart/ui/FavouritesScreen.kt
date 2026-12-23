package io.github.daino360.comicart.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.daino360.comicart.R
import io.github.daino360.comicart.container
import io.github.daino360.comicart.model.Listing
import io.github.daino360.comicart.ui.common.ListingCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavouritesScreen(onOpen: (String) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val container = context.container
    val flow = remember { container.listings.observeListings() }
    val all by flow.collectAsStateWithLifecycle(emptyList<Listing>())
    val notes by container.favourites.notes.collectAsStateWithLifecycle()

    fun toast(id: Int) = Toast.makeText(context, id, Toast.LENGTH_LONG).show()

    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            val ok = runCatching {
                context.contentResolver.openOutputStream(uri)!!.use { it.write(container.favourites.export().toByteArray()) }
            }.isSuccess
            toast(if (ok) R.string.backup_saved else R.string.backup_failed)
        }
    }
    val import = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val text = runCatching {
                context.contentResolver.openInputStream(uri)!!.use { it.readBytes().decodeToString() }
            }.getOrNull()
            val ok = text != null && container.favourites.import(text)
            toast(if (ok) R.string.backup_restored else R.string.backup_failed)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.favourites)) },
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { export.launch("comic-art-backup.json") }) {
                        Text(stringResource(R.string.backup_export))
                    }
                    OutlinedButton(onClick = { import.launch(arrayOf("*/*")) }) {
                        Text(stringResource(R.string.backup_import))
                    }
                }
            }
            val favourites = all.filter { it.id in notes }
            if (favourites.isEmpty()) item { Text(stringResource(R.string.fav_empty)) }
            items(favourites, key = { it.id }) {
                ListingCard(it, container.dataset.rates, null, Modifier.clickable { onOpen(it.id) })
            }
        }
    }
}
