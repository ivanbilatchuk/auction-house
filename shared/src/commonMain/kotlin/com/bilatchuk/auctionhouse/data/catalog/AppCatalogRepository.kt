package com.bilatchuk.auctionhouse.data.catalog

import com.bilatchuk.auctionhouse.data.auth.apiCall
import com.bilatchuk.auctionhouse.data.network.CatalogPaths
import com.bilatchuk.auctionhouse.data.network.dto.ItemDetailsDto
import com.bilatchuk.auctionhouse.data.network.dto.ItemDto
import com.bilatchuk.auctionhouse.data.network.dto.PagedResultDto
import com.bilatchuk.auctionhouse.data.network.toDomain
import com.bilatchuk.auctionhouse.domain.auth.AuthResult
import com.bilatchuk.auctionhouse.domain.catalog.CatalogRepository
import com.bilatchuk.auctionhouse.domain.catalog.LotDetails
import com.bilatchuk.auctionhouse.domain.catalog.LotPage
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class AppCatalogRepository(private val client: HttpClient) : CatalogRepository {

    override suspend fun getLots(page: Int, pageSize: Int): AuthResult<LotPage> =
        apiCall(
            request = {
                client.get(CatalogPaths.ITEMS) {
                    parameter("page", page)
                    parameter("pageSize", pageSize)
                    parameter("sortBy", "createdAt")
                    parameter("sortDir", "desc")
                }
            },
            onSuccess = { it.body<PagedResultDto<ItemDto>>().toDomain() },
        )

    override suspend fun getLotDetails(id: Long): AuthResult<LotDetails> =
        apiCall(
            request = { client.get(CatalogPaths.item(id)) },
            onSuccess = { it.body<ItemDetailsDto>().toDomain() },
        )
}
