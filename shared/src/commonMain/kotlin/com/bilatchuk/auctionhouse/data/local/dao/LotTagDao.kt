package com.bilatchuk.auctionhouse.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.bilatchuk.auctionhouse.data.local.entity.LotTagEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LotTagDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(tags: List<LotTagEntity>)

    @Update
    suspend fun update(tag: LotTagEntity)

    @Query("DELETE FROM lot_tags WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM lot_tags WHERE lot_id = :lotId")
    suspend fun deleteByLotId(lotId: Long)

    @Query("SELECT * FROM lot_tags ORDER BY lot_id, name")
    fun observeAll(): Flow<List<LotTagEntity>>
}
