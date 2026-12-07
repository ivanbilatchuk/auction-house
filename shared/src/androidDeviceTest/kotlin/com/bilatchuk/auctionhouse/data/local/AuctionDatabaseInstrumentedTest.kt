package com.bilatchuk.auctionhouse.data.local

import android.content.Context
import androidx.room3.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.bilatchuk.auctionhouse.data.collection.RoomCollectionRepository
import com.bilatchuk.auctionhouse.data.local.entity.LOT_STATUS_UNKNOWN
import com.bilatchuk.auctionhouse.data.local.entity.LotDetailsEntity
import com.bilatchuk.auctionhouse.data.local.entity.LotTagEntity
import com.bilatchuk.auctionhouse.data.local.entity.SavedLotEntity
import com.bilatchuk.auctionhouse.domain.catalog.Lot
import com.bilatchuk.auctionhouse.domain.catalog.LotDetails
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Lab 11: the Room database on a real Android device/emulator. The database is a file in the app's
 * `databases/` folder, opened through the same [getRoomDatabase] (driver, migrations) as the app.
 */
@RunWith(AndroidJUnit4::class)
class AuctionDatabaseInstrumentedTest {

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val dbPath = context.getDatabasePath(TEST_DB).absolutePath
    private lateinit var db: AuctionDatabase

    private fun open() = getRoomDatabase(Room.databaseBuilder<AuctionDatabase>(context, dbPath))

    private fun lotEntity(id: Long, savedAt: Long, status: String = "Listed") =
        SavedLotEntity(id, "SKU-$id", "Lot $id", "Coins", 100.0, 200.0, "USD", savedAt, status)

    private fun detailsEntity(lotId: Long) =
        LotDetailsEntity(lotId, "Mint", 1905, "France", "Private collection", "Paris", "Gold coin")

    @Before
    fun setUp() {
        context.deleteDatabase(TEST_DB)
        db = open()
    }

    @After
    fun tearDown() {
        db.close()
        context.deleteDatabase(TEST_DB)
    }

    @Test
    fun upsertInsertsThenUpdatesAndListsNewestFirst() = runTest {
        val dao = db.savedLotDao()

        dao.upsert(lotEntity(1, savedAt = 10))
        dao.upsert(lotEntity(2, savedAt = 20))
        dao.upsert(lotEntity(1, savedAt = 30, status = "Sold"))

        val all = dao.observeAll().first()
        assertEquals(listOf(1L, 2L), all.map { it.id })
        assertEquals("Sold", all.first().status)
        assertEquals(setOf(1L, 2L), dao.observeIds().first().toSet())
    }

    @Test
    fun detailsAreOneToOneWithLot() = runTest {
        db.savedLotDao().upsert(lotEntity(1, savedAt = 1))
        db.lotDetailsDao().insert(detailsEntity(1))
        db.lotDetailsDao().insert(detailsEntity(1).copy(condition = "Good")) // REPLACE, not a second row

        val withDetails = db.savedLotDao().observeSavedLotWithDetails().first().single()
        assertEquals("Good", withDetails.details?.condition)
        assertEquals(1, db.lotDetailsDao().observeAll().first().size)
    }

    @Test
    fun tagsAreOneToManyAndUniquePerLot() = runTest {
        db.savedLotDao().upsert(lotEntity(1, savedAt = 1))
        db.lotTagDao().insert(listOf(LotTagEntity(lotId = 1, name = "gold"), LotTagEntity(lotId = 1, name = "rare")))
        db.lotTagDao().insert(listOf(LotTagEntity(lotId = 1, name = "gold"))) // unique (lot_id, name): ignored

        val withTags = db.savedLotDao().observeSavedLotWithTagsList().first().single()
        assertEquals(listOf("gold", "rare"), withTags.tags.map { it.name }.sorted())
    }

    @Test
    fun foreignKeysRejectOrphanDetails() = runTest {
        assertFailsWith<Exception> { db.lotDetailsDao().insert(detailsEntity(lotId = 99)) }
        assertTrue(db.lotDetailsDao().observeAll().first().isEmpty())
    }

    @Test
    fun deletingLotCascadesToDetailsAndTags() = runTest {
        db.savedLotDao().upsert(lotEntity(1, savedAt = 1))
        db.lotDetailsDao().insert(detailsEntity(1))
        db.lotTagDao().insert(listOf(LotTagEntity(lotId = 1, name = "gold")))

        db.savedLotDao().deleteById(1)

        assertTrue(db.savedLotDao().observeAll().first().isEmpty())
        assertTrue(db.lotDetailsDao().observeAll().first().isEmpty())
        assertTrue(db.lotTagDao().observeAll().first().isEmpty())
    }

    @Test
    fun statusDefaultsToUnknown() = runTest {
        db.savedLotDao().upsert(SavedLotEntity(5, "SKU", "Lot", null, 1.0, 2.0, "USD", savedAt = 1))

        assertEquals(LOT_STATUS_UNKNOWN, db.savedLotDao().observeAll().first().single().status)
    }

    @Test
    fun repositoryRoundTripsLotThroughTheDatabase() = runTest {
        val repository = RoomCollectionRepository(db, now = { 1_000 })
        val lot = Lot(7, "SKU-7", "Mint coin", "Coins", 100.0, 200.0, "USD", "Listed")
        val details = LotDetails(lot, "Mint", 1905, "France", "Private collection, Paris", "Gold", listOf("gold", "rare"))

        repository.save(lot, details)

        val saved = repository.observeSavedLots().first().single()
        assertEquals(details.copy(tags = saved.details.tags), saved.details)
        assertEquals(setOf("gold", "rare"), saved.details.tags.toSet())
        assertEquals(1_000, saved.savedAtMillis)

        repository.remove(lot.id)
        assertTrue(repository.observeSavedIds().first().isEmpty())
    }

    @Test
    fun dataSurvivesReopeningTheDatabaseFile() = runTest {
        db.savedLotDao().upsert(lotEntity(1, savedAt = 1))
        db.lotDetailsDao().insert(detailsEntity(1))
        db.close()

        db = open()

        val full = db.savedLotDao().observeFull().first().single()
        assertEquals("Lot 1", full.lot.title)
        assertEquals("Paris", full.details?.provenancePlace)
        assertNull(full.tags.firstOrNull())
    }

    private companion object {
        const val TEST_DB = "auction_house_instrumented_test.db"
    }
}
