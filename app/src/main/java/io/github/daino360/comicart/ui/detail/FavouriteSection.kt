package io.github.daino360.comicart.ui.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.daino360.comicart.R
import io.github.daino360.comicart.container

@Composable
fun FavouriteSection(id: String) {
    val store = LocalContext.current.container.favourites
    val notes by store.notes.collectAsStateWithLifecycle()
    val note = notes[id]
    Column {
        OutlinedButton(onClick = { if (note == null) store.set(id, "") else store.remove(id) }) {
            Text(stringResource(if (note == null) R.string.fav_add else R.string.fav_remove))
        }
        if (note != null) {
            OutlinedTextField(
                value = note,
                onValueChange = { store.set(id, it) },
                label = { Text(stringResource(R.string.fav_note)) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
