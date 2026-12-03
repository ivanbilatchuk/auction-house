package com.bilatchuk.auctionhouse.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.bilatchuk.auctionhouse.data.local.entity.LotDetailsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LotDetailsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(details: LotDetailsEntity)

    @Update
    suspend fun update(details: LotDetailsEntity)

    @Query("DELETE FROM lot_details WHERE lot_id = :lotId")
    suspend fun deleteById(lotId: Long)

    @Query("SELECT * FROM lot_details")
    fun observeAll(): Flow<List<LotDetailsEntity>>
}
