package com.bilatchuk.auctionhouse

import androidx.compose.ui.window.ComposeUIViewController
import com.bilatchuk.auctionhouse.di.initKoin

fun MainViewController() = ComposeUIViewController(configure = { initKoin() }) { App() }
