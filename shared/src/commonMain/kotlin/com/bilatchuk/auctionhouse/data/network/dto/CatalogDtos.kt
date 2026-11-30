package com.bilatchuk.auctionhouse.data.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class PagedResultDto<T>(
    val items: List<T> = emptyList(),
    val totalCount: Int = 0,
    val page: Int = 1,
    val pageSize: Int = 0,
)

@Serializable
data class ItemDto(
    val id: Long,
    val sku: String = "",
    val title: String = "",
    val categoryName: String? = null,
    val estimateLow: Double = 0.0,
    val estimateHigh: Double = 0.0,
    val currency: String = "",
    val status: String = "",
)

@Serializable
data class ItemDetailsDto(
    val id: Long,
    val sku: String = "",
    val title: String = "",
    val categoryName: String? = null,
    val estimateLow: Double = 0.0,
    val estimateHigh: Double = 0.0,
    val currency: String = "",
    val status: String = "",
    val detail: ItemDetailDto? = null,
    val tags: List<ItemTagDto> = emptyList(),
)

@Serializable
data class ItemDetailDto(
    val condition: String = "",
    val productionYear: Int? = null,
    val countryOfOrigin: String? = null,
    val provenance: String? = null,
    val description: String? = null,
)

@Serializable
data class ItemTagDto(val name: String = "")
