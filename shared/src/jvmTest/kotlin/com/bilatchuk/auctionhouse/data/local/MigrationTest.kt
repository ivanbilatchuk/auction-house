package com.bilatchuk.auctionhouse.data.local

import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals

class MigrationTest {
    private val helper = MigrationTestHelper(
        schemaDirectoryPath = Path.of(System.getProperty("room.schemaDir")),
        databasePath = Files.createTempDirectory("migration").resolve(DATABASE_NAME),
        driver = BundledSQLiteDriver(),
        databaseClass = AuctionDatabase::class,
    )

    @Test
    fun migrate1To2_oldRowsGetDefaultStatus() = runTest {
        helper.createDatabase(1).use { it.insertVersion1Lot() }

        helper.runMigrationsAndValidate(2).use { db ->
            assertEquals(listOf("Coins", "Unknown"), db.row("SELECT category, status FROM saved_lots WHERE id = 7"))
        }
    }

    @Test
    fun migrate2To3_categoryRenamedWithoutLosingData() = runTest {
        helper.createDatabase(1).use { it.insertVersion1Lot() }
        helper.runMigrationsAndValidate(2).close()

        helper.runMigrationsAndValidate(3).use { db ->
            assertEquals(
                listOf("Coins", "Unknown"),
                db.row("SELECT category_name, status FROM saved_lots WHERE id = 7"),
            )
            assertEquals(listOf("2"), db.row("SELECT COUNT(*) FROM lot_tags WHERE lot_id = 7"))
        }
    }

    @Test
    fun migrate3To4_provenanceSplitIntoSourceAndPlace() = runTest {
        helper.createDatabase(3).use { db ->
            db.execSQL(
                "INSERT INTO saved_lots (id, sku, title, category_name, estimate_low, estimate_high, currency, saved_at, status) " +
                    "VALUES (7, 'SKU-7', 'Mint coin', 'Coins', 100.0, 200.0, 'USD', 1000, 'Live'), " +
                    "(8, 'SKU-8', 'Stamp', NULL, 1.0, 2.0, 'USD', 1000, 'Unknown'), " +
                    "(9, 'SKU-9', 'Watch', NULL, 1.0, 2.0, 'USD', 1000, 'Unknown')",
            )
            db.execSQL(
                "INSERT INTO lot_details (lot_id, condition, production_year, country, provenance, description) " +
                    "VALUES (7, 'Mint', 1905, 'France', 'Private collection, Lyon', 'Gold'), " +
                    "(8, NULL, NULL, NULL, 'Estate sale', NULL), (9, NULL, NULL, NULL, NULL, NULL)",
            )
        }

        helper.runMigrationsAndValidate(4, listOf(MIGRATION_3_4)).use { db ->
            val sql = "SELECT provenance_source, provenance_place, country, description FROM lot_details WHERE lot_id = "
            assertEquals(listOf("Private collection", "Lyon", "France", "Gold"), db.row(sql + 7))
            assertEquals(listOf("Estate sale", null, null, null), db.row(sql + 8))
            assertEquals(listOf(null, null, null, null), db.row(sql + 9))
            // The rebuilt table still cascades from saved_lots.
            db.execSQL("PRAGMA foreign_keys = ON")
            db.execSQL("DELETE FROM saved_lots WHERE id = 7")
            assertEquals(listOf("0"), db.row("SELECT COUNT(*) FROM lot_details WHERE lot_id = 7"))
        }
    }

    @Test
    fun migrate1To4_allStepsKeepVersion1Data() = runTest {
        helper.createDatabase(1).use { it.insertVersion1Lot() }

        helper.runMigrationsAndValidate(4, listOf(MIGRATION_3_4)).use { db ->
            assertEquals(
                listOf("Mint coin", "Coins", "Unknown"),
                db.row("SELECT title, category_name, status FROM saved_lots WHERE id = 7"),
            )
            assertEquals(
                listOf("Mint", "1905", "Private collection", "Lyon"),
                db.row("SELECT condition, production_year, provenance_source, provenance_place FROM lot_details WHERE lot_id = 7"),
            )
            assertEquals(listOf("2"), db.row("SELECT COUNT(*) FROM lot_tags WHERE lot_id = 7"))
        }
    }

    @Test
    fun splitProvenance_matchesMigrationAndJoinsBack() {
        assertEquals("Private collection" to "Lyon", splitProvenance("Private collection, Lyon"))
        assertEquals("Estate sale" to null, splitProvenance("Estate sale"))
        assertEquals(null to null, splitProvenance(null))
        assertEquals("Private collection, Lyon", joinProvenance("Private collection", "Lyon"))
        assertEquals(null, joinProvenance(null, null))
    }

    private fun SQLiteConnection.insertVersion1Lot() {
        execSQL(
            "INSERT INTO saved_lots (id, sku, title, category, estimate_low, estimate_high, currency, saved_at) " +
                "VALUES (7, 'SKU-7', 'Mint coin', 'Coins', 100.0, 200.0, 'USD', 1000)",
        )
        execSQL(
            "INSERT INTO lot_details (lot_id, condition, production_year, country, provenance, description) " +
                "VALUES (7, 'Mint', 1905, 'France', 'Private collection, Lyon', 'Gold')",
        )
        execSQL("INSERT INTO lot_tags (lot_id, name) VALUES (7, 'gold'), (7, 'rare')")
    }
}

/** First row of [sql] as strings (null stays null). */
internal fun SQLiteConnection.row(sql: String): List<String?> = prepare(sql).use { st ->
    check(st.step()) { "No rows for: $sql" }
    List(st.getColumnCount()) { i -> if (st.isNull(i)) null else st.getText(i) }
}
