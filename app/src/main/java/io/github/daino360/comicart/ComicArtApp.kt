package io.github.daino360.comicart

import android.app.Application
import android.content.Context
import androidx.room.Room
import io.github.daino360.comicart.data.AppDatabase
import io.github.daino360.comicart.data.FavouritesStore
import io.github.daino360.comicart.data.HiddenStore
import io.github.daino360.comicart.data.ListingRepository
import io.github.daino360.comicart.data.SettingsStore
import io.github.daino360.comicart.data.SavedSearchRepository
import io.github.daino360.comicart.dataset.Dataset
import io.github.daino360.comicart.model.search.AliasDictionary
import io.github.daino360.comicart.model.search.SearchEngine

class ComicArtApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        ListingCheckJob.schedule(this)
    }
}

/** Manual dependency container (small app; no DI framework needed). */
class AppContainer(context: Context) {
    val dataset = Dataset(context)
    val database: AppDatabase = Room.databaseBuilder(context, AppDatabase::class.java, "comicart.db")
        .addMigrations(AppDatabase.MIGRATION_1_2)
        .build()
    val hidden = HiddenStore(context)
    val settings = SettingsStore(context)
    val favourites = FavouritesStore(context, hidden)
    val listings = ListingRepository(database.listingDao(), dataset, hidden)
    val savedSearches = SavedSearchRepository(database.savedSearchDao())
    val searchEngine: SearchEngine by lazy { SearchEngine(AliasDictionary.bundled()) }
}

val Context.container: AppContainer get() = (applicationContext as ComicArtApp).container
