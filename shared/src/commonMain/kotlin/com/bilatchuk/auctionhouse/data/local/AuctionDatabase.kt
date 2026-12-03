package com.bilatchuk.auctionhouse.data.local

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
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
    version = 2,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
    ],
)
@ConstructedBy(AuctionDatabaseConstructor::class)
abstract class AuctionDatabase : RoomDatabase() {
    abstract fun savedLotDao(): SavedLotDao
    abstract fun lotDetailsDao(): LotDetailsDao
    abstract fun lotTagDao(): LotTagDao
}

@Suppress("KotlinNoActualForExpect")
expect object AuctionDatabaseConstructor : RoomDatabaseConstructor<AuctionDatabase> {
    override fun initialize(): AuctionDatabase
}

fun getRoomDatabase(builder: RoomDatabase.Builder<AuctionDatabase>): AuctionDatabase =
    builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
