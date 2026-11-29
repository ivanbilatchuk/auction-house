package com.bilatchuk.auctionhouse

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.bilatchuk.auctionhouse.di.initKoin
import com.bilatchuk.auctionhouse.di.platformModule

fun main() = application {
    initKoin(platformModule())
    Window(
        onCloseRequest = ::exitApplication,
        title = "AuctionHouse",
    ) {
        App()
    }
}