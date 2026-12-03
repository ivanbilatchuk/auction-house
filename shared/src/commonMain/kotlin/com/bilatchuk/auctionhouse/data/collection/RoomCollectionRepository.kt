package com.bilatchuk.auctionhouse.data.collection

import androidx.room3.withWriteTransaction
import com.bilatchuk.auctionhouse.data.local.AuctionDatabase
import com.bilatchuk.auctionhouse.domain.catalog.Lot
import com.bilatchuk.auctionhouse.domain.catalog.LotDetails
import com.bilatchuk.auctionhouse.domain.collection.CollectionRepository
import com.bilatchuk.auctionhouse.domain.collection.SavedLot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

class RoomCollectionRepository(
    private val database: AuctionDatabase,
    private val now: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) : CollectionRepository {
    private val lotDao = database.savedLotDao()
    private val detailsDao = database.lotDetailsDao()
    private val tagDao = database.lotTagDao()

    override fun observeSavedIds(): Flow<Set<Long>> = lotDao.observeIds().map { it.toSet() }

    override fun observeSavedLots(): Flow<List<SavedLot>> =
        lotDao.observeFull().map { list -> list.map { it.toDomain() } }

    override suspend fun save(lot: Lot, details: LotDetails?) {
        database.withWriteTransaction {
            lotDao.upsert(lot.toEntity(savedAt = now()))
            tagDao.deleteByLotId(lot.id)
            if (details == null) {
                detailsDao.deleteById(lot.id)
            } else {
                detailsDao.insert(details.toDetailsEntity())
                tagDao.insert(details.toTagEntities())
            }
        }
    }

    override suspend fun remove(id: Long) = lotDao.deleteById(id)
}
