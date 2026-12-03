package com.bilatchuk.auctionhouse.di

import com.bilatchuk.auctionhouse.data.local.getDatabaseBuilder
import com.bilatchuk.auctionhouse.data.network.ApiConfig
import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.dsl.module

fun platformModule() = module {
    single { KSafe() }
    single<HttpClientEngine> { OkHttp.create() }
    single { ApiConfig.Default }
    single { getDatabaseBuilder() }
}
