package com.bilatchuk.auctionhouse

import androidx.compose.ui.window.ComposeUIViewController
import com.bilatchuk.auctionhouse.di.initKoin
import com.bilatchuk.auctionhouse.di.platformModule

fun MainViewController() = ComposeUIViewController(configure = { initKoin(platformModule()) }) { App() }
