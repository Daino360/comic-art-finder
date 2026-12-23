package io.github.daino360.comicart.data

import io.github.daino360.comicart.dataset.Dataset
import io.github.daino360.comicart.model.Listing
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ListingRepository(private val dao: ListingDao, private val dataset: Dataset) {

    fun observeListings(): Flow<List<Listing>> = dao.observeAll().map { rows -> rows.map { it.toListing() } }

    /** Loads the flavour's initial data (sample data in the sample build; nothing in the live build). */
    suspend fun seedIfEmpty() {
        if (dao.count() > 0) return
        val initial = dataset.initialListings()
        if (initial.isNotEmpty()) dao.upsertAll(initial.map(ListingEntity::from))
    }
}
