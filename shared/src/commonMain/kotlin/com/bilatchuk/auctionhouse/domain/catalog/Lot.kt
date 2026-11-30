package com.bilatchuk.auctionhouse.domain.catalog

data class Lot(
    val id: Long,
    val sku: String,
    val title: String,
    val category: String?,
    val estimateLow: Double,
    val estimateHigh: Double,
    val currency: String,
    val status: String,
)

data class LotPage(
    val lots: List<Lot>,
    val page: Int,
    val totalCount: Int,
)

data class LotDetails(
    val lot: Lot,
    val condition: String?,
    val year: Int?,
    val country: String?,
    val provenance: String?,
    val description: String?,
    val tags: List<String>,
)
