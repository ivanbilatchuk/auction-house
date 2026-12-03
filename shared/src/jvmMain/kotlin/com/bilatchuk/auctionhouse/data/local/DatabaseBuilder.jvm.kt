package com.bilatchuk.auctionhouse.data.local

import androidx.room3.Room
import androidx.room3.RoomDatabase
import java.io.File

fun getDatabaseBuilder(): RoomDatabase.Builder<AuctionDatabase> {
    val dir = File(System.getProperty("user.home"), ".auctionhouse").apply { mkdirs() }
    return Room.databaseBuilder<AuctionDatabase>(name = File(dir, DATABASE_NAME).absolutePath)
}
