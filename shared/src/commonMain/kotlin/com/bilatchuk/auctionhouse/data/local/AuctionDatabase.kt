package com.bilatchuk.auctionhouse.data.local

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RenameColumn
import androidx.room3.RoomDatabaseConstructor
import androidx.room3.migration.AutoMigrationSpec
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.bilatchuk.auctionhouse.data.local.dao.LotDetailsDao
import com.bilatchuk.auctionhouse.data.local.dao.LotTagDao
import com.bilatchuk.auctionhouse.data.local.dao.SavedLotDao
import com.bilatchuk.auctionhouse.data.local.entity.LotDetailsEntity
import com.bilatchuk.auctionhouse.data.local.entity.LotTagEntity
import com.bilatchuk.auctionhouse.data.local.entity.SavedLotEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

const val DATABASE_NAME = "auction_house.db"

@Database(
    entities = [SavedLotEntity::class, LotDetailsEntity::class, LotTagEntity::class],
    version = 4,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3, spec = Migration2To3::class),
    ],
)
@ConstructedBy(AuctionDatabaseConstructor::class)
abstract class AuctionDatabase : RoomDatabase() {
    abstract fun savedLotDao(): SavedLotDao
    abstract fun lotDetailsDao(): LotDetailsDao
    abstract fun lotTagDao(): LotTagDao
}

/** v2 -> v3: Room cannot tell a rename from drop + add, so the spec says it explicitly. */
@RenameColumn(tableName = "saved_lots", fromColumnName = "category", toColumnName = "category_name")
class Migration2To3 : AutoMigrationSpec

@Suppress("KotlinNoActualForExpect")
expect object AuctionDatabaseConstructor : RoomDatabaseConstructor<AuctionDatabase> {
    override fun initialize(): AuctionDatabase
}

fun getRoomDatabase(builder: RoomDatabase.Builder<AuctionDatabase>): AuctionDatabase =
    builder
        .addMigrations(MIGRATION_3_4)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
