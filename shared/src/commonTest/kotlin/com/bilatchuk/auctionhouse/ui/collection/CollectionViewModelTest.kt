package com.bilatchuk.auctionhouse.ui.collection

import com.bilatchuk.auctionhouse.domain.collection.ObserveSavedLotsUseCase
import com.bilatchuk.auctionhouse.domain.collection.RemoveSavedLotUseCase
import com.bilatchuk.auctionhouse.testing.FakeCollectionRepository
import com.bilatchuk.auctionhouse.testing.runViewModelTest
import com.bilatchuk.auctionhouse.testing.testDetails
import com.bilatchuk.auctionhouse.testing.testLot
import kotlinx.coroutines.launch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CollectionViewModelTest {

    private val repository = FakeCollectionRepository()
    // Created inside each test: `stateIn(viewModelScope)` must start after Dispatchers.Main is replaced.
    private fun viewModel() = CollectionViewModel(ObserveSavedLotsUseCase(repository), RemoveSavedLotUseCase(repository))

    @Test
    fun stateIsNullUntilCollected() = runViewModelTest {
        val vm = viewModel()
        assertNull(vm.state.value.lots, "null means 'still loading', not 'empty'")
    }

    @Test
    fun stateFollowsSavedLots() = runViewModelTest {
        val vm = viewModel()
        backgroundScope.launch { vm.state.collect {} }
        assertEquals(emptyList(), vm.state.value.lots)

        repository.save(testLot, testDetails)

        assertEquals(listOf(testLot.id), vm.state.value.lots?.map { it.details.lot.id })
    }

    @Test
    fun removeDeletesLot() = runViewModelTest {
        val vm = viewModel()
        backgroundScope.launch { vm.state.collect {} }
        repository.save(testLot, testDetails)

        vm.onAction(CollectionAction.OnRemove(testLot.id))

        assertEquals(emptyList(), vm.state.value.lots)
    }
}
