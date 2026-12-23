package io.github.daino360.comicart.dataset

import android.content.Context
import io.github.daino360.comicart.model.ExchangeRates
import io.github.daino360.comicart.model.Listing

/** LIVE flavour: no built-in data. Listings and exchange rates come only from the backend (milestone 5). */
@Suppress("UNUSED_PARAMETER")
class Dataset(context: Context) {
    val bannerRes: Int? = null

    /** Real ECB rates arrive with the backend in milestone 5; until then only same-currency prices compare. */
    val rates: ExchangeRates? = null
    val ratesNoteRes: Int? = null

    suspend fun initialListings(): List<Listing> = emptyList()
}
