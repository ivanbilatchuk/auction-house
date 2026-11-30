package com.bilatchuk.auctionhouse.data.network

import com.bilatchuk.auctionhouse.data.network.dto.ItemDetailsDto
import com.bilatchuk.auctionhouse.data.network.dto.ItemDto
import com.bilatchuk.auctionhouse.data.network.dto.PagedResultDto
import com.bilatchuk.auctionhouse.domain.catalog.Lot
import com.bilatchuk.auctionhouse.domain.catalog.LotDetails
import com.bilatchuk.auctionhouse.domain.catalog.LotPage

object CatalogPaths {
    const val ITEMS = "api/items"
    fun item(id: Long) = "api/items/$id"
}

fun ItemDto.toDomain() = Lot(
    id = id,
    sku = sku,
    title = title,
    category = categoryName,
    estimateLow = estimateLow,
    estimateHigh = estimateHigh,
    currency = currency,
    status = status,
)

fun PagedResultDto<ItemDto>.toDomain() = LotPage(
    lots = items.map { it.toDomain() },
    page = page,
    totalCount = totalCount,
)

fun ItemDetailsDto.toDomain() = LotDetails(
    lot = Lot(id, sku, title, categoryName, estimateLow, estimateHigh, currency, status),
    condition = detail?.condition?.takeIf { it.isNotBlank() },
    year = detail?.productionYear,
    country = detail?.countryOfOrigin,
    provenance = detail?.provenance,
    description = detail?.description,
    tags = tags.map { it.name }.filter { it.isNotBlank() },
)
