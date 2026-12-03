package com.bilatchuk.auctionhouse.di

import android.content.Context
import com.bilatchuk.auctionhouse.data.local.getDatabaseBuilder
import com.bilatchuk.auctionhouse.data.network.ApiConfig
import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.dsl.module

fun platformModule(context: Context) = module {
    single { KSafe(context.applicationContext) }
    single<HttpClientEngine> { OkHttp.create() }
    single { ApiConfig.Default }
    single { getDatabaseBuilder(context) }
}
