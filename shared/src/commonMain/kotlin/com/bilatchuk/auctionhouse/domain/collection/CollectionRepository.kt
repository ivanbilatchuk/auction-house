package com.bilatchuk.auctionhouse.domain.collection

import com.bilatchuk.auctionhouse.domain.catalog.Lot
import com.bilatchuk.auctionhouse.domain.catalog.LotDetails
import kotlinx.coroutines.flow.Flow

interface CollectionRepository {
    fun observeSavedIds(): Flow<Set<Long>>

    fun observeSavedLots(): Flow<List<SavedLot>>

    suspend fun save(lot: Lot, details: LotDetails?)

    suspend fun remove(id: Long)
}
