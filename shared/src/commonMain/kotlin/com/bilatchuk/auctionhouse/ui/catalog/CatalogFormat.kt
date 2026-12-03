package com.bilatchuk.auctionhouse.ui.catalog

import auction_house.shared.generated.resources.Res
import auction_house.shared.generated.resources.catalog_error_auth
import auction_house.shared.generated.resources.catalog_error_forbidden
import auction_house.shared.generated.resources.lot_condition_excellent
import auction_house.shared.generated.resources.lot_condition_fair
import auction_house.shared.generated.resources.lot_condition_good
import auction_house.shared.generated.resources.lot_condition_mint
import auction_house.shared.generated.resources.lot_condition_near_mint
import auction_house.shared.generated.resources.lot_condition_poor
import auction_house.shared.generated.resources.lot_status_draft
import auction_house.shared.generated.resources.lot_status_in_auction
import auction_house.shared.generated.resources.lot_status_listed
import auction_house.shared.generated.resources.lot_status_sold
import auction_house.shared.generated.resources.lot_status_withdrawn
import auction_house.shared.generated.resources.lot_status_unknown
import com.bilatchuk.auctionhouse.domain.auth.AuthError
import com.bilatchuk.auctionhouse.domain.catalog.Lot
import com.bilatchuk.auctionhouse.ui.auth.message
import org.jetbrains.compose.resources.StringResource
import kotlin.math.roundToLong

val AuthError.catalogMessage: StringResource
    get() = when (this) {
        AuthError.InvalidCredentials, AuthError.SessionExpired -> Res.string.catalog_error_auth
        AuthError.AccountLocked, AuthError.EmailNotConfirmed -> Res.string.catalog_error_forbidden
        else -> message
    }

val Throwable.catalogMessage: StringResource
    get() = ((this as? LotsLoadException)?.error ?: AuthError.Unknown).catalogMessage

val Lot.statusLabel: StringResource?
    get() = when (status) {
        "Draft" -> Res.string.lot_status_draft
        "Listed" -> Res.string.lot_status_listed
        "InAuction" -> Res.string.lot_status_in_auction
        "Sold" -> Res.string.lot_status_sold
        "Withdrawn" -> Res.string.lot_status_withdrawn
        "Unknown" -> Res.string.lot_status_unknown
        else -> null
    }

fun conditionLabel(condition: String): StringResource? = when (condition) {
    "Mint" -> Res.string.lot_condition_mint
    "NearMint" -> Res.string.lot_condition_near_mint
    "Excellent" -> Res.string.lot_condition_excellent
    "Good" -> Res.string.lot_condition_good
    "Fair" -> Res.string.lot_condition_fair
    "Poor" -> Res.string.lot_condition_poor
    else -> null
}

val Lot.estimateText: String
    get() {
        val symbol = when (currency.uppercase()) {
            "UAH" -> "₴"
            "USD" -> "$"
            "EUR" -> "€"
            "GBP" -> "£"
            else -> currency
        }
        val low = groupThousands(estimateLow)
        val high = groupThousands(estimateHigh)
        return if (low == high) "$symbol $low" else "$symbol $low – $high"
    }

private fun groupThousands(value: Double): String =
    value.roundToLong().toString().reversed().chunked(3).joinToString(" ").reversed()
