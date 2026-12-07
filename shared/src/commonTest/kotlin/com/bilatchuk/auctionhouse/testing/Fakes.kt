package com.bilatchuk.auctionhouse.testing

import com.bilatchuk.auctionhouse.domain.auth.AuthError
import com.bilatchuk.auctionhouse.domain.auth.AuthRepository
import com.bilatchuk.auctionhouse.domain.auth.AuthResult
import com.bilatchuk.auctionhouse.domain.auth.User
import com.bilatchuk.auctionhouse.domain.catalog.CatalogRepository
import com.bilatchuk.auctionhouse.domain.catalog.Lot
import com.bilatchuk.auctionhouse.domain.catalog.LotDetails
import com.bilatchuk.auctionhouse.domain.catalog.LotPage
import com.bilatchuk.auctionhouse.domain.collection.CollectionRepository
import com.bilatchuk.auctionhouse.domain.collection.SavedLot
import com.bilatchuk.auctionhouse.domain.onboarding.OnboardingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

/**
 * Runs a ViewModel test: `viewModelScope` uses `Dispatchers.Main`, which is replaced by an unconfined test
 * dispatcher, so coroutines launched by the ViewModel run eagerly inside [runTest].
 */
@OptIn(ExperimentalCoroutinesApi::class)
fun runViewModelTest(body: suspend TestScope.() -> Unit) {
    val dispatcher = UnconfinedTestDispatcher()
    Dispatchers.setMain(dispatcher)
    try {
        runTest(dispatcher) { body() }
    } finally {
        Dispatchers.resetMain()
    }
}

val testUser = User(id = "user-1", userName = "ivan", email = "ivan@example.com", displayName = "Ivan", roles = listOf("User"))

val testLot = Lot(3, "STP-GB-1840-PB", "Penny Black, 1840", "Stamps", 300.0, 600.0, "USD", "Listed")

val testDetails = LotDetails(testLot, "Excellent", 1840, "United Kingdom", "Royal collection, London", "First stamp", listOf("rare"))

class FakeAuthRepository(
    var loggedIn: Boolean = false,
    var loginResult: AuthResult<User> = AuthResult.Success(testUser),
    var registerResult: AuthResult<Unit> = AuthResult.Success(Unit),
    var resetResult: AuthResult<Unit> = AuthResult.Success(Unit),
    var resendResult: AuthResult<Unit> = AuthResult.Success(Unit),
    var currentUserResult: AuthResult<User> = AuthResult.Success(testUser),
) : AuthRepository {
    val calls = mutableListOf<String>()
    val expired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    override fun hasSession() = loggedIn
    override val sessionExpired: Flow<Unit> = expired

    override suspend fun login(email: String, password: String): AuthResult<User> {
        calls += "login:$email"
        return loginResult
    }

    override suspend fun register(userName: String, email: String, password: String): AuthResult<Unit> {
        calls += "register:$userName:$email"
        return registerResult
    }

    override suspend fun requestPasswordReset(email: String): AuthResult<Unit> {
        calls += "reset:$email"
        return resetResult
    }

    override suspend fun resendVerification(email: String): AuthResult<Unit> {
        calls += "resend:$email"
        return resendResult
    }

    override suspend fun currentUser(): AuthResult<User> {
        calls += "currentUser"
        return currentUserResult
    }

    override suspend fun logout() {
        calls += "logout"
        loggedIn = false
    }
}

class FakeCatalogRepository(
    var details: Map<Long, AuthResult<LotDetails>> = emptyMap(),
) : CatalogRepository {
    val detailRequests = mutableListOf<Long>()

    override suspend fun getLots(page: Int, pageSize: Int): AuthResult<LotPage> =
        AuthResult.Success(LotPage(listOf(testLot), page, 1))

    override suspend fun getLotDetails(id: Long): AuthResult<LotDetails> {
        detailRequests += id
        return details[id] ?: AuthResult.Failure(AuthError.Unknown)
    }
}

class FakeCollectionRepository : CollectionRepository {
    val saved = MutableStateFlow<Map<Long, SavedLot>>(emptyMap())

    override fun observeSavedIds(): Flow<Set<Long>> = saved.map { it.keys }
    override fun observeSavedLots(): Flow<List<SavedLot>> = saved.map { it.values.toList() }

    override suspend fun save(lot: Lot, details: LotDetails?) {
        val saved = SavedLot(details ?: LotDetails(lot, null, null, null, null, null, emptyList()), details != null, 0)
        this.saved.value += lot.id to saved
    }

    override suspend fun remove(id: Long) {
        saved.value -= id
    }
}

class FakeOnboardingRepository(var completed: Boolean = false) : OnboardingRepository {
    override fun isOnboardingCompleted() = completed
    override fun setOnboardingCompleted() {
        completed = true
    }
}
