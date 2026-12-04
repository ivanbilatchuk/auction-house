package com.bilatchuk.auctionhouse.data.local

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * v3 -> v4, written by hand: `lot_details.provenance` ("Private collection, Lyon") is split into
 * `provenance_source` ("Private collection") and `provenance_place` ("Lyon") at the first comma.
 * An auto migration can't do this because the data itself has to be transformed, so the table is
 * rebuilt: create the new shape, copy rows with the split, drop the old table, rename.
 */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `lot_details_new` (" +
                "`lot_id` INTEGER NOT NULL, `condition` TEXT, `production_year` INTEGER, `country` TEXT, " +
                "`provenance_source` TEXT, `provenance_place` TEXT, `description` TEXT, " +
                "PRIMARY KEY(`lot_id`), " +
                "FOREIGN KEY(`lot_id`) REFERENCES `saved_lots`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        )
        connection.execSQL(
            """
            INSERT INTO lot_details_new
                (lot_id, condition, production_year, country, provenance_source, provenance_place, description)
            SELECT lot_id, condition, production_year, country,
                NULLIF(TRIM(CASE WHEN INSTR(provenance, ',') > 0
                    THEN SUBSTR(provenance, 1, INSTR(provenance, ',') - 1) ELSE provenance END), ''),
                NULLIF(TRIM(CASE WHEN INSTR(provenance, ',') > 0
                    THEN SUBSTR(provenance, INSTR(provenance, ',') + 1) END), ''),
                description
            FROM lot_details
            """.trimIndent(),
        )
        connection.execSQL("DROP TABLE lot_details")
        connection.execSQL("ALTER TABLE lot_details_new RENAME TO lot_details")
    }
}

/** Same split as [MIGRATION_3_4], for details saved from the network after the upgrade. */
fun splitProvenance(provenance: String?): Pair<String?, String?> {
    if (provenance == null) return null to null
    val source = provenance.substringBefore(',').trim().ifEmpty { null }
    val place = provenance.substringAfter(',', missingDelimiterValue = "").trim().ifEmpty { null }
    return source to place
}

fun joinProvenance(source: String?, place: String?): String? =
    listOfNotNull(source, place).joinToString(", ").ifEmpty { null }
