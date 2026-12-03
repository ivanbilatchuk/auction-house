package com.bilatchuk.auctionhouse.domain.collection

import com.bilatchuk.auctionhouse.domain.catalog.LotDetails

data class SavedLot(
    val details: LotDetails,
    val hasDetails: Boolean,
    val savedAtMillis: Long,
)
