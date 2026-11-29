package com.bilatchuk.auctionhouse.di

import com.bilatchuk.auctionhouse.data.network.ApiConfig
import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import org.koin.dsl.module

fun platformModule() = module {
    single { KSafe() }
    single<HttpClientEngine> { Darwin.create() }
    single { ApiConfig(baseUrl = "http://localhost:5000/") }
}
