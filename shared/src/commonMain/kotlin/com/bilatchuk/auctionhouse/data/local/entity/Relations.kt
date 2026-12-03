package com.bilatchuk.auctionhouse.data.local.entity

import androidx.room3.Embedded
import androidx.room3.Relation

data class SavedLotWithDetails(
    @Embedded val lot: SavedLotEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["lot_id"])
    val details: LotDetailsEntity?,
)

data class SavedLotWithTags(
    @Embedded val lot: SavedLotEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["lot_id"])
    val tags: List<LotTagEntity>,
)

data class SavedLotFull(
    @Embedded val lot: SavedLotEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["lot_id"])
    val details: LotDetailsEntity?,
    @Relation(parentColumns = ["id"], entityColumns = ["lot_id"])
    val tags: List<LotTagEntity>,
)
