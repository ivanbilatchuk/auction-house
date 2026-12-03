package com.bilatchuk.auctionhouse.data.local

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.bilatchuk.auctionhouse.data.collection.RoomCollectionRepository
import com.bilatchuk.auctionhouse.domain.auth.AuthError
import com.bilatchuk.auctionhouse.domain.auth.AuthResult
import com.bilatchuk.auctionhouse.domain.catalog.CatalogRepository
import com.bilatchuk.auctionhouse.domain.catalog.Lot
import com.bilatchuk.auctionhouse.domain.catalog.LotDetails
import com.bilatchuk.auctionhouse.domain.catalog.LotPage
import com.bilatchuk.auctionhouse.domain.collection.ToggleSaveResult
import com.bilatchuk.auctionhouse.domain.collection.ToggleSavedLotUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CollectionDatabaseTest {
    private val db = Room.inMemoryDatabaseBuilder<AuctionDatabase>()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
    private var clock = 1_000L
    private val repository = RoomCollectionRepository(db, now = { clock++ })

    @AfterTest
    fun close() = db.close()

    private val lot = Lot(7, "SKU-7", "Mint coin", "Coins", 100.0, 200.0, "USD", "Listed")
    private val details = LotDetails(lot, "Mint", 1905, "France", "Private collection", "Gold", listOf("gold", "rare"))

    @Test
    fun savesLotWithDetailsAndTags() = runBlocking {
        repository.save(lot, details)

        val oneToOne = db.savedLotDao().observeSavedLotWithDetails().first().single()
        assertEquals("France", oneToOne.details?.country)
        val oneToMany = db.savedLotDao().observeSavedLotWithTagsList().first().single()
        assertEquals(setOf("gold", "rare"), oneToMany.tags.map { it.name }.toSet())

        val saved = repository.observeSavedLots().first().single()
        assertTrue(saved.hasDetails)
        assertEquals(1905, saved.details.year)
        assertEquals(setOf(7L), repository.observeSavedIds().first())
    }

    @Test
    fun resavingReplacesTagsWithoutDuplicates() = runBlocking {
        repository.save(lot, details)
        repository.save(lot, details.copy(tags = listOf("silver")))

        assertEquals(1, db.savedLotDao().observeAll().first().size)
        assertEquals(listOf("silver"), db.lotTagDao().observeAll().first().map { it.name })
    }

    @Test
    fun removingLotCascadesToDetailsAndTags() = runBlocking {
        repository.save(lot, details)
        repository.remove(lot.id)

        assertTrue(repository.observeSavedLots().first().isEmpty())
        assertTrue(db.lotDetailsDao().observeAll().first().isEmpty())
        assertTrue(db.lotTagDao().observeAll().first().isEmpty())
    }

    @Test
    fun toggleFetchesDetailsThenRemovesOnSecondTap() = runBlocking {
        val toggle = ToggleSavedLotUseCase(repository, FakeCatalog(AuthResult.Success(details)))

        assertEquals(ToggleSaveResult.Saved(withDetails = true), toggle(lot, isSaved = false))
        assertEquals("Private collection", repository.observeSavedLots().first().single().details.provenance)

        assertEquals(ToggleSaveResult.Removed, toggle(lot, isSaved = true))
        assertTrue(repository.observeSavedIds().first().isEmpty())
    }

    @Test
    fun toggleKeepsCardWhenDetailsFail() = runBlocking {
        val toggle = ToggleSavedLotUseCase(repository, FakeCatalog(AuthResult.Failure(AuthError.Network)))

        assertEquals(ToggleSaveResult.Saved(withDetails = false), toggle(lot, isSaved = false))
        val saved = repository.observeSavedLots().first().single()
        assertFalse(saved.hasDetails)
        assertNull(saved.details.country)
        assertEquals("Mint coin", saved.details.lot.title)
    }

    @Test
    fun dataSurvivesReopeningDatabaseFile() = runBlocking {
        val file = Files.createTempDirectory("auction-db").resolve(DATABASE_NAME).toString()
        fun open() = getRoomDatabase(Room.databaseBuilder<AuctionDatabase>(name = file))

        open().also { RoomCollectionRepository(it).save(lot, details) }.close()
        val reopened = open()
        try {
            assertEquals("Mint coin", RoomCollectionRepository(reopened).observeSavedLots().first().single().details.lot.title)
        } finally {
            reopened.close()
        }
    }

    private class FakeCatalog(private val details: AuthResult<LotDetails>) : CatalogRepository {
        override suspend fun getLots(page: Int, pageSize: Int): AuthResult<LotPage> = error("not used")
        override suspend fun getLotDetails(id: Long): AuthResult<LotDetails> = details
    }
}
