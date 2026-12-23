package io.github.daino360.comicart.data

import io.github.daino360.comicart.dataset.Dataset
import io.github.daino360.comicart.model.Listing
import io.github.daino360.comicart.model.search.SavedSearch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ListingRepository(private val dao: ListingDao, private val dataset: Dataset) {

    fun observeListings(): Flow<List<Listing>> = dao.observeAll().map { rows -> rows.map { it.toListing() } }

    /** Loads the flavour's built-in data (sample data in the sample build; nothing in the live build). */
    suspend fun refreshBuiltIn() {
        val initial = dataset.initialListings()
        if (initial.isNotEmpty()) dao.upsertAll(initial.map(ListingEntity::from))
    }
}

class SavedSearchRepository(private val dao: SavedSearchDao) {
    fun observe(): Flow<List<SavedSearch>> = dao.observeAll().map { rows -> rows.map { it.toSavedSearch() } }
    suspend fun save(s: SavedSearch) = dao.upsert(SavedSearchEntity.from(s, System.currentTimeMillis()))
    suspend fun delete(id: String) = dao.delete(id)
}
