package io.github.daino360.comicart.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import io.github.daino360.comicart.model.Listing
import io.github.daino360.comicart.model.ListingJson
import io.github.daino360.comicart.model.search.SavedSearch
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.Json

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

@Entity(tableName = "saved_searches")
data class SavedSearchEntity(
    @PrimaryKey val id: String,
    val name: String,
    val json: String,
    val createdEpochMs: Long,
) {
    fun toSavedSearch(): SavedSearch = json.let { Json { ignoreUnknownKeys = true }.decodeFromString(SavedSearch.serializer(), it) }

    companion object {
        fun from(s: SavedSearch, now: Long) =
            SavedSearchEntity(s.id, s.name, Json.encodeToString(SavedSearch.serializer(), s), now)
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

@Dao
interface SavedSearchDao {
    @Query("SELECT * FROM saved_searches ORDER BY createdEpochMs DESC")
    fun observeAll(): Flow<List<SavedSearchEntity>>

    @Upsert
    suspend fun upsert(item: SavedSearchEntity)

    @Query("DELETE FROM saved_searches WHERE id = :id")
    suspend fun delete(id: String)
}

@Database(entities = [ListingEntity::class, SavedSearchEntity::class], version = 2, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun listingDao(): ListingDao
    abstract fun savedSearchDao(): SavedSearchDao

    companion object {
        /** v1 (milestone 1) -> v2: adds saved searches. Keeps everything already stored. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `saved_searches` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, " +
                        "`json` TEXT NOT NULL, `createdEpochMs` INTEGER NOT NULL, PRIMARY KEY(`id`))",
                )
            }
        }
    }
}
