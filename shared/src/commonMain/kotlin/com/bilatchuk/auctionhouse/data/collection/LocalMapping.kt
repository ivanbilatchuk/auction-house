package com.bilatchuk.auctionhouse.data.collection

import com.bilatchuk.auctionhouse.data.local.entity.LOT_STATUS_UNKNOWN
import com.bilatchuk.auctionhouse.data.local.joinProvenance
import com.bilatchuk.auctionhouse.data.local.splitProvenance
import com.bilatchuk.auctionhouse.data.local.entity.LotDetailsEntity
import com.bilatchuk.auctionhouse.data.local.entity.LotTagEntity
import com.bilatchuk.auctionhouse.data.local.entity.SavedLotEntity
import com.bilatchuk.auctionhouse.data.local.entity.SavedLotFull
import com.bilatchuk.auctionhouse.domain.catalog.Lot
import com.bilatchuk.auctionhouse.domain.catalog.LotDetails
import com.bilatchuk.auctionhouse.domain.collection.SavedLot

fun Lot.toEntity(savedAt: Long) = SavedLotEntity(
    id = id,
    sku = sku,
    title = title,
    category = category,
    estimateLow = estimateLow,
    estimateHigh = estimateHigh,
    currency = currency,
    savedAt = savedAt,
    status = status.ifBlank { LOT_STATUS_UNKNOWN },
)

fun LotDetails.toDetailsEntity(): LotDetailsEntity {
    val (source, place) = splitProvenance(provenance)
    return LotDetailsEntity(
        lotId = lot.id,
        condition = condition,
        productionYear = year,
        country = country,
        provenanceSource = source,
        provenancePlace = place,
        description = description,
    )
}

fun LotDetails.toTagEntities() = tags.distinct().map { LotTagEntity(lotId = lot.id, name = it) }

fun SavedLotEntity.toDomain() = Lot(
    id = id,
    sku = sku,
    title = title,
    category = category,
    estimateLow = estimateLow,
    estimateHigh = estimateHigh,
    currency = currency,
    status = status,
)

fun SavedLotFull.toDomain() = SavedLot(
    details = LotDetails(
        lot = lot.toDomain(),
        condition = details?.condition,
        year = details?.productionYear,
        country = details?.country,
        provenance = details?.let { joinProvenance(it.provenanceSource, it.provenancePlace) },
        description = details?.description,
        tags = tags.map { it.name },
    ),
    hasDetails = details != null,
    savedAtMillis = lot.savedAt,
)
