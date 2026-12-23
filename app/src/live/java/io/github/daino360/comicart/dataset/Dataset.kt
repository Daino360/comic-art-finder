package io.github.daino360.comicart.dataset

import android.content.Context
import io.github.daino360.comicart.model.Listing

/** LIVE flavour: no built-in data. Listings come only from the backend (milestone 5). */
@Suppress("UNUSED_PARAMETER")
class Dataset(context: Context) {
    val bannerRes: Int? = null

    suspend fun initialListings(): List<Listing> = emptyList()
}
