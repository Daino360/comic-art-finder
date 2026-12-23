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
    val id = openId
    if (id == null) {
        SearchScreen(onOpen = { openId = it })
    } else {
        BackHandler { openId = null }
        DetailScreen(id, onOpen = { openId = it }, onBack = { openId = null })
    }
}
