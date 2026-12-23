package io.github.daino360.comicart.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import io.github.daino360.comicart.model.Listing
import io.github.daino360.comicart.model.ListingJson
import kotlinx.coroutines.flow.Flow

/** A cached listing: the full record as JSON plus a few indexed columns for queries. */
@Entity(tableName = "listings")
data class ListingEntity(
    @PrimaryKey val id: String,
    val title: String,
    val sourceId: String,
    val priceMinor: Long?,
    val currency: String?,
    val auctionEndEpochMs: Long?,
    val firstSeenEpochMs: Long,
    val lastCheckedEpochMs: Long,
    val isSample: Boolean,
    val json: String,
) {
    fun toListing(): Listing = ListingJson.decode(json)

    companion object {
        fun from(l: Listing) = ListingEntity(
            id = l.id,
            title = l.title,
            sourceId = l.source.id,
            priceMinor = l.price?.amountMinor,
            currency = l.price?.currency,
            auctionEndEpochMs = l.auctionEndEpochMs,
            firstSeenEpochMs = l.firstSeenEpochMs,
            lastCheckedEpochMs = l.lastCheckedEpochMs,
            isSample = l.isSample,
            json = ListingJson.encode(l),
        )
    }
}

@Dao
interface ListingDao {
    @Query("SELECT * FROM listings ORDER BY firstSeenEpochMs DESC")
    fun observeAll(): Flow<List<ListingEntity>>

    @Query("SELECT COUNT(*) FROM listings")
    suspend fun count(): Int

    @Upsert
    suspend fun upsertAll(items: List<ListingEntity>)
}

@Database(entities = [ListingEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun listingDao(): ListingDao
}
