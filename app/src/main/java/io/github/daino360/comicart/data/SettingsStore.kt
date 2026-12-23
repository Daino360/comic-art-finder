package io.github.daino360.comicart.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class Settings(
    val follows: Set<String> = emptySet(),
    val notifyNewListings: Boolean = false,
    val notifyAuctionEnding: Boolean = false,
)

/** Followed names and notification choices. Kept only on the phone. */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val state = MutableStateFlow(
        Settings(
            prefs.getStringSet("follows", emptySet()).orEmpty().toSet(),
            prefs.getBoolean("new", false),
            prefs.getBoolean("auction", false),
        ),
    )
    val settings: StateFlow<Settings> = state

    fun update(value: Settings) {
        prefs.edit()
            .putStringSet("follows", value.follows)
            .putBoolean("new", value.notifyNewListings)
            .putBoolean("auction", value.notifyAuctionEnding)
            .apply()
        state.value = value
    }
}
