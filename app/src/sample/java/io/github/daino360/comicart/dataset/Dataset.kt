package io.github.daino360.comicart.dataset

import android.content.Context
import io.github.daino360.comicart.R
import io.github.daino360.comicart.model.Listing
import io.github.daino360.comicart.model.ListingJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** SAMPLE flavour: loads invented, clearly labelled listings. This file does not exist in the live build. */
class Dataset(private val context: Context) {
    val bannerRes: Int? = R.string.dataset_banner

    suspend fun initialListings(): List<Listing> = withContext(Dispatchers.IO) {
        val text = context.assets.open(ASSET).bufferedReader().use { it.readText() }
        ListingJson.decodeList(text).onEach {
            check(it.isSample && it.title.startsWith("SAMPLE")) { "Unlabelled sample listing ${it.id}" }
        }
    }

    companion object {
        const val ASSET = "sample_listings.json"
    }
}
