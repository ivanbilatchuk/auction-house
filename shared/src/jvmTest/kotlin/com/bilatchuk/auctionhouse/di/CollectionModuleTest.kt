package com.bilatchuk.auctionhouse.di

import androidx.room3.Room
import com.bilatchuk.auctionhouse.data.auth.StoredSession
import com.bilatchuk.auctionhouse.data.auth.TokenStorage
import com.bilatchuk.auctionhouse.data.local.AuctionDatabase
import com.bilatchuk.auctionhouse.ui.catalog.CatalogViewModel
import com.bilatchuk.auctionhouse.ui.collection.CollectionViewModel
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertSame

class CollectionModuleTest {
    private val testOverrides = module {
        single { Room.inMemoryDatabaseBuilder<AuctionDatabase>() }
        single<TokenStorage> {
            object : TokenStorage {
                override suspend fun load(): StoredSession? = null
                override fun peek(): StoredSession? = null
                override suspend fun save(session: StoredSession) = Unit
                override suspend fun clear() = Unit
            }
        }
    }

    @AfterTest
    fun tearDown() = stopKoin()

    @Test
    fun resolvesCollectionGraphWithSingleDatabase() {
        val koin = startKoin { modules(platformModule(), networkModule, appModule, testOverrides) }.koin
        koin.get<CollectionViewModel>()
        koin.get<CatalogViewModel>()
        val db = koin.get<AuctionDatabase>()
        assertSame(db, koin.get<AuctionDatabase>())
        db.close()
    }
}
