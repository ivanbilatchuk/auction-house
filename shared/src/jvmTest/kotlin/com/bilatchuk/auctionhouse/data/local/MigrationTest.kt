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
