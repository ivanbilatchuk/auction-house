package com.bilatchuk.auctionhouse.data.local.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import com.bilatchuk.auctionhouse.data.local.entity.SavedLotEntity
import com.bilatchuk.auctionhouse.data.local.entity.SavedLotFull
import com.bilatchuk.auctionhouse.data.local.entity.SavedLotWithDetails
import com.bilatchuk.auctionhouse.data.local.entity.SavedLotWithTags
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedLotDao {
    @Upsert
    suspend fun upsert(lot: SavedLotEntity)

    @Query("DELETE FROM saved_lots WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM saved_lots ORDER BY saved_at DESC")
    fun observeAll(): Flow<List<SavedLotEntity>>

    @Query("SELECT id FROM saved_lots")
    fun observeIds(): Flow<List<Long>>

    @Transaction
    @Query("SELECT * FROM saved_lots ORDER BY saved_at DESC")
    fun observeSavedLotWithDetails(): Flow<List<SavedLotWithDetails>>

    @Transaction
    @Query("SELECT * FROM saved_lots ORDER BY saved_at DESC")
    fun observeSavedLotWithTagsList(): Flow<List<SavedLotWithTags>>

    @Transaction
    @Query("SELECT * FROM saved_lots ORDER BY saved_at DESC")
    fun observeFull(): Flow<List<SavedLotFull>>
}
