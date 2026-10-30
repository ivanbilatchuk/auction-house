package com.bilatchuk.auctionhouse

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.bilatchuk.auctionhouse.di.initKoin

fun main() = application {
    initKoin()
    Window(
        onCloseRequest = ::exitApplication,
        title = "AuctionHouse",
    ) {
        App()
    }
}