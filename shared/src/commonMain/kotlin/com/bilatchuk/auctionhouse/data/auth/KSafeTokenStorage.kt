package com.bilatchuk.auctionhouse.data.auth

import co.touchlab.kermit.Logger
import eu.anifantakis.lib.ksafe.KSafe
import kotlinx.serialization.builtins.nullable

class KSafeTokenStorage(private val ksafe: KSafe) : TokenStorage {
    private val log = Logger.withTag("TokenStorage")

    override suspend fun load(): StoredSession? = ksafe.get(KEY, null, serializer)

    override fun peek(): StoredSession? = ksafe.getDirect(KEY, null, serializer)

    override suspend fun save(session: StoredSession) {
        ksafe.put(KEY, session, serializer)
        log.i { "Session saved for user ${session.userId}" }
    }

    override suspend fun clear() {
        ksafe.delete(KEY)
        log.i { "Session cleared" }
    }

    private companion object {
        const val KEY = "auth_session"
        val serializer = StoredSession.serializer().nullable
    }
}
