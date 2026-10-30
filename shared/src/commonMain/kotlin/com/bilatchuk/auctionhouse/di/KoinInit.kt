package com.bilatchuk.auctionhouse.di

import org.koin.core.context.startKoin
import org.koin.mp.KoinPlatform

fun initKoin() {
    if (KoinPlatform.getKoinOrNull() == null) {
        startKoin { modules(appModule) }
    }
}
