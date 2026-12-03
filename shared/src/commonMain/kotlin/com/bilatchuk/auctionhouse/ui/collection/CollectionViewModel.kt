package com.bilatchuk.auctionhouse.ui.collection

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.bilatchuk.auctionhouse.domain.collection.ObserveSavedLotsUseCase
import com.bilatchuk.auctionhouse.domain.collection.RemoveSavedLotUseCase
import com.bilatchuk.auctionhouse.domain.collection.SavedLot
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class CollectionState(
    val lots: List<SavedLot>? = null,
)

sealed interface CollectionAction {
    data class OnRemove(val id: Long) : CollectionAction
}

class CollectionViewModel(
    observeSavedLots: ObserveSavedLotsUseCase,
    private val removeSavedLot: RemoveSavedLotUseCase,
) : ViewModel() {
    private val log = Logger.withTag("CollectionViewModel")

    val state: StateFlow<CollectionState> = observeSavedLots()
        .map { CollectionState(lots = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CollectionState())

    fun onAction(action: CollectionAction) {
        when (action) {
            is CollectionAction.OnRemove -> viewModelScope.launch {
                log.d { "Remove lot ${action.id}" }
                removeSavedLot(action.id)
            }
        }
    }
}
