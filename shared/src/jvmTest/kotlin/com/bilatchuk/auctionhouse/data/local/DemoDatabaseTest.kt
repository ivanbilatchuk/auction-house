package com.bilatchuk.auctionhouse.data.local

import androidx.room3.Room
import com.bilatchuk.auctionhouse.data.collection.RoomCollectionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals

/** Opens a copy of docs/demo/auction_house-v1.db (made with schema v1) the same way the app does. */
class DemoDatabaseTest {
    @Test
    fun demoDatabaseFromVersion1OpensInCurrentVersion() = runTest {
        val copy = Files.createTempDirectory("demo-db").resolve(DATABASE_NAME).toFile()
        File(System.getProperty("demo.dbV1")).copyTo(copy)

        val db = getRoomDatabase(Room.databaseBuilder<AuctionDatabase>(name = copy.absolutePath))
        try {
            val lots = RoomCollectionRepository(db).observeSavedLots().first().associateBy { it.details.lot.id }
            assertEquals(setOf(1L, 2L, 3L), lots.keys)
            assertEquals("Coins", lots.getValue(1).details.lot.category)
            assertEquals("France", lots.getValue(1).details.country)
            assertEquals(setOf("chronometer", "swiss"), lots.getValue(3).details.tags.toSet())
        } finally {
            db.close()
        }
    }
}
