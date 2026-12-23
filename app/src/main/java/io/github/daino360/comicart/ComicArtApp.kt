package io.github.daino360.comicart

import android.app.Application
import android.content.Context
import androidx.room.Room
import io.github.daino360.comicart.data.AppDatabase
import io.github.daino360.comicart.data.ListingRepository
import io.github.daino360.comicart.dataset.Dataset

class ComicArtApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

/** Manual dependency container (small app; no DI framework needed). */
class AppContainer(context: Context) {
    val database: AppDatabase = Room.databaseBuilder(context, AppDatabase::class.java, "comicart.db").build()
    val listings = ListingRepository(database.listingDao(), Dataset(context))
}

val Context.container: AppContainer get() = (applicationContext as ComicArtApp).container
