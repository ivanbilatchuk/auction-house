package com.bilatchuk.auctionhouse.di

import com.bilatchuk.auctionhouse.data.auth.AppAuthRepository
import com.bilatchuk.auctionhouse.data.auth.KSafeTokenStorage
import com.bilatchuk.auctionhouse.data.auth.SessionEvents
import com.bilatchuk.auctionhouse.data.auth.TokenStorage
import com.bilatchuk.auctionhouse.data.catalog.AppCatalogRepository
import com.bilatchuk.auctionhouse.data.network.HttpClientFactory
import com.bilatchuk.auctionhouse.domain.auth.AuthRepository
import com.bilatchuk.auctionhouse.domain.catalog.CatalogRepository
import org.koin.dsl.module

val networkModule = module {
    single<TokenStorage> { KSafeTokenStorage(get()) }
    single { SessionEvents() }
    single { HttpClientFactory.create(engine = get(), config = get(), tokenStorage = get(), sessionEvents = get()) }
    single<AuthRepository> { AppAuthRepository(client = get(), tokenStorage = get(), sessionEvents = get()) }
    single<CatalogRepository> { AppCatalogRepository(client = get()) }
}
