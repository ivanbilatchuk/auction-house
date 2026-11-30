package com.bilatchuk.auctionhouse.ui.catalog

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import co.touchlab.kermit.Logger
import com.bilatchuk.auctionhouse.domain.auth.AuthError
import com.bilatchuk.auctionhouse.domain.auth.AuthResult
import com.bilatchuk.auctionhouse.domain.catalog.GetLotDetailsUseCase
import com.bilatchuk.auctionhouse.domain.catalog.GetLotsPageUseCase
import com.bilatchuk.auctionhouse.domain.catalog.Lot
import com.bilatchuk.auctionhouse.domain.catalog.LotDetails
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val PAGE_SIZE = 20

@Immutable
data class CatalogState(
    val selectedId: Long? = null,
    val preview: Lot? = null,
    val details: LotDetails? = null,
    val isDetailsLoading: Boolean = false,
    val detailsError: AuthError? = null,
)

sealed class CatalogAction {
    data class OnLotSelected(val id: Long, val preview: Lot? = null) : CatalogAction()
    data object OnRetryDetails : CatalogAction()
}

@Stable
class CatalogViewModel(
    getLotsPage: GetLotsPageUseCase,
    private val getLotDetails: GetLotDetailsUseCase,
) : ViewModel() {
    private val log = Logger.withTag("CatalogViewModel")

    val lots: Flow<PagingData<Lot>> = Pager(
        config = PagingConfig(
            pageSize = PAGE_SIZE,
            initialLoadSize = PAGE_SIZE,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = { LotsPagingSource(getLotsPage, PAGE_SIZE) },
    ).flow.cachedIn(viewModelScope)

    private val _state = MutableStateFlow(CatalogState())
    val state: StateFlow<CatalogState> = _state.asStateFlow()

    private var detailsJob: Job? = null

    fun onAction(action: CatalogAction) {
        when (action) {
            is CatalogAction.OnLotSelected -> select(action.id, action.preview)
            CatalogAction.OnRetryDetails -> _state.value.selectedId?.let { loadDetails(it) }
        }
    }

    private fun select(id: Long, preview: Lot?) {
        val current = _state.value
        if (current.selectedId == id && (current.details != null || current.isDetailsLoading)) return
        _state.update {
            CatalogState(selectedId = id, preview = preview ?: it.preview?.takeIf { lot -> lot.id == id })
        }
        loadDetails(id)
    }

    private fun loadDetails(id: Long) {
        detailsJob?.cancel()
        detailsJob = viewModelScope.launch {
            _state.update { it.copy(isDetailsLoading = true, detailsError = null) }
            when (val result = getLotDetails(id)) {
                is AuthResult.Success -> _state.update { it.copy(details = result.value, isDetailsLoading = false) }
                is AuthResult.Failure -> {
                    log.w { "Lot $id details failed: ${result.error}" }
                    _state.update { it.copy(isDetailsLoading = false, detailsError = result.error) }
                }
            }
        }
    }
}
