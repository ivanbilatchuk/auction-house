package com.bilatchuk.auctionhouse.domain.catalog

import com.bilatchuk.auctionhouse.domain.auth.AuthResult

interface CatalogRepository {
    suspend fun getLots(page: Int, pageSize: Int): AuthResult<LotPage>

    suspend fun getLotDetails(id: Long): AuthResult<LotDetails>
}
