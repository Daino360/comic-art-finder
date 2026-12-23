package io.github.daino360.comicart.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.daino360.comicart.data.ListingRepository
import io.github.daino360.comicart.model.Listing
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ListingListViewModel(private val repository: ListingRepository) : ViewModel() {
    val listings: StateFlow<List<Listing>?> =
        repository.observeListings().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        viewModelScope.launch { repository.seedIfEmpty() }
    }
}
