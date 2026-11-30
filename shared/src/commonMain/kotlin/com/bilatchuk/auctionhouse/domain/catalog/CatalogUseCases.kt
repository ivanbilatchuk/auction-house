package com.bilatchuk.auctionhouse.domain.catalog

import com.bilatchuk.auctionhouse.domain.auth.AuthResult

class GetLotsPageUseCase(private val repository: CatalogRepository) {
    suspend operator fun invoke(page: Int, pageSize: Int): AuthResult<LotPage> = repository.getLots(page, pageSize)
}

class GetLotDetailsUseCase(private val repository: CatalogRepository) {
    suspend operator fun invoke(id: Long): AuthResult<LotDetails> = repository.getLotDetails(id)
}
