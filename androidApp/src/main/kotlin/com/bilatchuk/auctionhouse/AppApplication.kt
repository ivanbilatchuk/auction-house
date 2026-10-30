package com.bilatchuk.auctionhouse

import android.app.Application
import com.bilatchuk.auctionhouse.di.initKoin

class AppApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        initKoin()
    }
}
