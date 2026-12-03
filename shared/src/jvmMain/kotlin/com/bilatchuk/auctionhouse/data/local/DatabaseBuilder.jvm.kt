package com.bilatchuk.auctionhouse.data.local

import androidx.room3.Room
import androidx.room3.RoomDatabase
import co.touchlab.kermit.Logger
import java.io.File

private val log = Logger.withTag("DatabaseBuilder")

fun getDatabaseBuilder(): RoomDatabase.Builder<AuctionDatabase> {
    val dbFile = File(appDataDir(), DATABASE_NAME)
    moveLegacyDatabase(dbFile)
    return Room.databaseBuilder<AuctionDatabase>(name = dbFile.absolutePath)
}

/** A persistent per-user location (java.io.tmpdir may be cleared on reboot). */
private fun appDataDir(): File {
    val os = System.getProperty("os.name").lowercase()
    val home = System.getProperty("user.home")
    val dir = when {
        "win" in os -> File(System.getenv("APPDATA") ?: home, "AuctionHouse")
        "mac" in os -> File(home, "Library/Application Support/AuctionHouse")
        else -> File(home, ".local/share/AuctionHouse")
    }
    return dir.apply { mkdirs() }
}

/** Lab 9 kept the file in ~/.auctionhouse; move it (with its WAL/SHM files) so saved lots are not lost. */
private fun moveLegacyDatabase(target: File) {
    val legacy = File(File(System.getProperty("user.home"), ".auctionhouse"), DATABASE_NAME)
    if (!legacy.exists() || target.exists()) return
    listOf("", "-wal", "-shm").forEach { suffix ->
        val from = File(legacy.path + suffix)
        if (from.exists()) from.copyTo(File(target.path + suffix))
    }
    listOf("", "-wal", "-shm").forEach { File(legacy.path + it).delete() }
    legacy.parentFile.delete()
    log.i { "Moved database from ${legacy.path} to ${target.path}" }
}
