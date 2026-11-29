package com.bilatchuk.auctionhouse

import android.app.Application
import com.bilatchuk.auctionhouse.di.initKoin
import com.bilatchuk.auctionhouse.di.platformModule

class AppApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        initKoin(platformModule(this))
    }
}
