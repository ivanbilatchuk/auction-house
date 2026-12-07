package com.bilatchuk.auctionhouse.ui.catalog

import com.bilatchuk.auctionhouse.domain.auth.AuthError
import com.bilatchuk.auctionhouse.domain.auth.AuthResult
import com.bilatchuk.auctionhouse.domain.catalog.GetLotDetailsUseCase
import com.bilatchuk.auctionhouse.domain.catalog.GetLotsPageUseCase
import com.bilatchuk.auctionhouse.domain.collection.ObserveSavedLotIdsUseCase
import com.bilatchuk.auctionhouse.domain.collection.ToggleSavedLotUseCase
import com.bilatchuk.auctionhouse.testing.FakeCatalogRepository
import com.bilatchuk.auctionhouse.testing.FakeCollectionRepository
import com.bilatchuk.auctionhouse.testing.runViewModelTest
import com.bilatchuk.auctionhouse.testing.testDetails
import com.bilatchuk.auctionhouse.testing.testLot
import kotlinx.coroutines.launch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CatalogViewModelTest {

    private val catalog = FakeCatalogRepository(details = mapOf(testLot.id to AuthResult.Success(testDetails)))
    private val collection = FakeCollectionRepository()

    private fun viewModel() = CatalogViewModel(
        GetLotsPageUseCase(catalog),
        GetLotDetailsUseCase(catalog),
        ObserveSavedLotIdsUseCase(collection),
        ToggleSavedLotUseCase(collection, catalog),
    )

    @Test
    fun selectingLotShowsPreviewAndLoadsDetails() = runViewModelTest {
        val vm = viewModel()

        vm.onAction(CatalogAction.OnLotSelected(testLot.id, testLot))

        with(vm.state.value) {
            assertEquals(testLot.id, selectedId)
            assertEquals(testLot, preview)
            assertEquals(testDetails, details)
            assertFalse(isDetailsLoading)
            assertNull(detailsError)
        }
    }

    @Test
    fun selectingSameLotAgainDoesNotReload() = runViewModelTest {
        val vm = viewModel()

        vm.onAction(CatalogAction.OnLotSelected(testLot.id, testLot))
        vm.onAction(CatalogAction.OnLotSelected(testLot.id))

        assertEquals(listOf(testLot.id), catalog.detailRequests)
    }

    @Test
    fun failedDetailsCanBeRetried() = runViewModelTest {
        catalog.details = mapOf(testLot.id to AuthResult.Failure(AuthError.Network))
        val vm = viewModel()

        vm.onAction(CatalogAction.OnLotSelected(testLot.id, testLot))
        assertEquals(AuthError.Network, vm.state.value.detailsError)

        catalog.details = mapOf(testLot.id to AuthResult.Success(testDetails))
        vm.onAction(CatalogAction.OnRetryDetails)

        assertNull(vm.state.value.detailsError)
        assertEquals(testDetails, vm.state.value.details)
        assertEquals(listOf(testLot.id, testLot.id), catalog.detailRequests)
    }

    @Test
    fun toggleSaveAddsAndRemovesLotFromCollection() = runViewModelTest {
        val vm = viewModel()
        backgroundScope.launch { vm.savedIds.collect {} }
        vm.onAction(CatalogAction.OnLotSelected(testLot.id, testLot))

        vm.onAction(CatalogAction.OnToggleSave(testLot))

        assertEquals(setOf(testLot.id), vm.savedIds.value)
        assertTrue(collection.saved.value.getValue(testLot.id).hasDetails, "already loaded details are reused")
        assertEquals(listOf(testLot.id), catalog.detailRequests)
        assertEquals(emptySet(), vm.state.value.pendingSaveIds)

        vm.onAction(CatalogAction.OnToggleSave(testLot))

        assertEquals(emptySet(), vm.savedIds.value)
    }
}
