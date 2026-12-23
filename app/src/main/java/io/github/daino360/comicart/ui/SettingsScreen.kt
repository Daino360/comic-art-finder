package io.github.daino360.comicart.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.rememberCoroutineScope
import io.github.daino360.comicart.ListingCheckJob
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.daino360.comicart.R
import io.github.daino360.comicart.container
import io.github.daino360.comicart.model.Listing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val container = LocalContext.current.container
    val settings by container.settings.settings.collectAsStateWithLifecycle()
    val hidden by container.hidden.keys.collectAsStateWithLifecycle()
    val flow = remember { container.listings.observeIncludingHidden() }
    val all by flow.collectAsStateWithLifecycle(emptyList<Listing>())
    var name by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    fun askPermission() {
        if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = { TextButton(onClick = onBack) { Text(stringResource(R.string.back)) } },
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.following), style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.follow_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    container.settings.update(settings.copy(follows = settings.follows + name.trim()))
                    name = ""
                },
            ) { Text(stringResource(R.string.follow)) }
            settings.follows.sorted().forEach { followed ->
                Entry(followed, stringResource(R.string.remove)) {
                    container.settings.update(settings.copy(follows = settings.follows - followed))
                }
            }

            Text(stringResource(R.string.notifications), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.notifications_later), style = MaterialTheme.typography.bodySmall)
            Toggle(stringResource(R.string.notify_new), settings.notifyNewListings) {
                container.settings.update(settings.copy(notifyNewListings = it))
                if (it) askPermission()
            }
            Toggle(stringResource(R.string.notify_auction), settings.notifyAuctionEnding) {
                container.settings.update(settings.copy(notifyAuctionEnding = it))
                if (it) askPermission()
            }
            TextButton(onClick = { scope.launch { ListingCheckJob.check(context.applicationContext) } }) {
                Text(stringResource(R.string.check_now))
            }

            Text(stringResource(R.string.hidden_items), style = MaterialTheme.typography.titleMedium)
            if (hidden.isEmpty()) Text(stringResource(R.string.nothing_hidden))
            hidden.sorted().forEach { key ->
                val id = key.substringAfter(':')
                val label = if (key.startsWith("source:")) {
                    stringResource(R.string.hidden_source, all.firstOrNull { it.source.id == id }?.source?.name ?: id)
                } else {
                    all.firstOrNull { it.id == id }?.title ?: id
                }
                Entry(label, stringResource(R.string.unhide)) { container.hidden.unhide(key) }
            }
        }
    }
}

@Composable
private fun Entry(label: String, action: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        TextButton(onClick = onClick) { Text(action) }
    }
}

@Composable
private fun Toggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
