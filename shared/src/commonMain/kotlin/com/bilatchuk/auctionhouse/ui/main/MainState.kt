package com.bilatchuk.auctionhouse.ui.main

import androidx.compose.runtime.Immutable
import com.bilatchuk.auctionhouse.navigation.Route

@Immutable
data class MainState(
    val startRoute: Route,
)
