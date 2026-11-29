package com.bilatchuk.auctionhouse.data.auth

interface TokenStorage {
    suspend fun load(): StoredSession?

    fun peek(): StoredSession?

    suspend fun save(session: StoredSession)

    suspend fun clear()
}
