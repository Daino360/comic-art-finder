package io.github.daino360.comicart.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.daino360.comicart.ui.detail.DetailScreen
import io.github.daino360.comicart.ui.search.SearchScreen

@Composable
fun AppRoot() {
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    var favourites by rememberSaveable { mutableStateOf(false) }
    var settings by rememberSaveable { mutableStateOf(false) }
    var directory by rememberSaveable { mutableStateOf<String?>(null) }
    val id = openId
    val directoryQuery = directory
    if (id == null && directoryQuery != null) {
        BackHandler { directory = null }
        DirectoryScreen(directoryQuery, onBack = { directory = null })
    } else if (id == null && settings) {
        BackHandler { settings = false }
        SettingsScreen(onBack = { settings = false })
    } else if (id == null && favourites) {
        BackHandler { favourites = false }
        FavouritesScreen(onOpen = { openId = it }, onBack = { favourites = false })
    } else if (id == null) {
        SearchScreen(
            onOpen = { openId = it },
            onFavourites = { favourites = true },
            onSettings = { settings = true },
            onDirectory = { directory = it },
        )
    } else {
        BackHandler { openId = null }
        DetailScreen(id, onOpen = { openId = it }, onBack = { openId = null })
    }
}
