package io.github.daino360.comicart.model

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/** Shared JSON settings for listings (sample assets, Room storage, backend sync). */
object ListingJson {
    val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
        explicitNulls = false
    }

    fun decodeList(text: String): List<Listing> = json.decodeFromString(ListSerializer(Listing.serializer()), text)
    fun encode(listing: Listing): String = json.encodeToString(Listing.serializer(), listing)
    fun decode(text: String): Listing = json.decodeFromString(Listing.serializer(), text)
}
