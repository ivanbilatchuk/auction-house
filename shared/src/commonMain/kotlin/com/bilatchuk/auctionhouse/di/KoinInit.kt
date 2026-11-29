package com.bilatchuk.auctionhouse.di

import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.mp.KoinPlatform

fun initKoin(platform: Module) {
    if (KoinPlatform.getKoinOrNull() == null) {
        startKoin { modules(platform, networkModule, appModule) }
    }
}
