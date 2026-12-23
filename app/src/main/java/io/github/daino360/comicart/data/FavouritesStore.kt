package io.github.daino360.comicart.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject

/** Favourite listing ids, each with a personal note. Kept only on the phone. */
class FavouritesStore(context: Context, private val hidden: HiddenStore) {
    private val prefs = context.getSharedPreferences("favourites", Context.MODE_PRIVATE)
    private val state = MutableStateFlow(
        runCatching { parse(JSONObject(prefs.getString("data", "{}")!!)) }.getOrDefault(emptyMap()),
    )
    val notes: StateFlow<Map<String, String>> = state

    fun set(id: String, note: String) = save(state.value + (id to note))
    fun remove(id: String) = save(state.value - id)

    fun export(): String = JSONObject()
        .put("favourites", JSONObject(state.value))
        .put("hidden", JSONArray(hidden.keys.value))
        .toString(2)

    /** Adds the backup to what is already saved. Returns false, changing nothing, if the file is not a backup. */
    fun import(text: String): Boolean = runCatching {
        val json = JSONObject(text)
        val favourites = parse(json.getJSONObject("favourites"))
        val array = json.getJSONArray("hidden")
        val keys = (0 until array.length()).map { array.getString(it) }
        save(state.value + favourites)
        hidden.restore(keys)
    }.isSuccess

    private fun parse(json: JSONObject) = json.keys().asSequence().associateWith { json.getString(it) }

    private fun save(value: Map<String, String>) {
        prefs.edit().putString("data", JSONObject(value).toString()).apply()
        state.value = value
    }
}
