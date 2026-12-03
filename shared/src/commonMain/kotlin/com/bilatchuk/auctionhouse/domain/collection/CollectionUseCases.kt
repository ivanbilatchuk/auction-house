package com.bilatchuk.auctionhouse.domain.collection

import com.bilatchuk.auctionhouse.domain.auth.AuthResult
import com.bilatchuk.auctionhouse.domain.catalog.CatalogRepository
import com.bilatchuk.auctionhouse.domain.catalog.Lot
import com.bilatchuk.auctionhouse.domain.catalog.LotDetails
import kotlinx.coroutines.flow.Flow

class ObserveSavedLotIdsUseCase(private val repository: CollectionRepository) {
    operator fun invoke(): Flow<Set<Long>> = repository.observeSavedIds()
}

class ObserveSavedLotsUseCase(private val repository: CollectionRepository) {
    operator fun invoke(): Flow<List<SavedLot>> = repository.observeSavedLots()
}

class RemoveSavedLotUseCase(private val repository: CollectionRepository) {
    suspend operator fun invoke(id: Long) = repository.remove(id)
}

sealed interface ToggleSaveResult {
    data class Saved(val withDetails: Boolean) : ToggleSaveResult
    data object Removed : ToggleSaveResult
}

class ToggleSavedLotUseCase(
    private val collection: CollectionRepository,
    private val catalog: CatalogRepository,
) {
    suspend operator fun invoke(lot: Lot, isSaved: Boolean, knownDetails: LotDetails? = null): ToggleSaveResult {
        if (isSaved) {
            collection.remove(lot.id)
            return ToggleSaveResult.Removed
        }
        val details = knownDetails?.takeIf { it.lot.id == lot.id }
            ?: (catalog.getLotDetails(lot.id) as? AuthResult.Success)?.value
        collection.save(lot, details)
        return ToggleSaveResult.Saved(withDetails = details != null)
    }
}
