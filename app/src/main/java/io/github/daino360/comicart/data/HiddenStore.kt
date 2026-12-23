package io.github.daino360.comicart.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Listings and sources the user chose to hide. Kept only on the phone. */
class HiddenStore(context: Context) {
    private val prefs = context.getSharedPreferences("hidden", Context.MODE_PRIVATE)
    private val state = MutableStateFlow(prefs.getStringSet(KEY, emptySet()).orEmpty().toSet())
    val keys: StateFlow<Set<String>> = state

    fun hideListing(id: String) = save(state.value + "listing:$id")
    fun hideSource(id: String) = save(state.value + "source:$id")
    fun restore(keys: List<String>) = save(state.value + keys)
    fun unhide(key: String) = save(state.value - key)
    fun clear() = save(emptySet())

    private fun save(value: Set<String>) {
        prefs.edit().putStringSet(KEY, value).apply()
        state.value = value
    }

    private companion object { const val KEY = "keys" }
}
