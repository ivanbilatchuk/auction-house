package com.bilatchuk.auctionhouse.ui.catalog

import androidx.paging.PagingSource
import androidx.paging.PagingState
import co.touchlab.kermit.Logger
import com.bilatchuk.auctionhouse.domain.auth.AuthError
import com.bilatchuk.auctionhouse.domain.auth.AuthResult
import com.bilatchuk.auctionhouse.domain.catalog.GetLotsPageUseCase
import com.bilatchuk.auctionhouse.domain.catalog.Lot

private const val FIRST_PAGE = 1

class LotsPagingSource(
    private val getLotsPage: GetLotsPageUseCase,
    private val pageSize: Int,
) : PagingSource<Int, Lot>() {
    private val log = Logger.withTag("LotsPagingSource")

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Lot> {
        val page = params.key ?: FIRST_PAGE
        log.d { "Loading page $page (size $pageSize)" }
        return when (val result = getLotsPage(page = page, pageSize = pageSize)) {
            is AuthResult.Success -> {
                val lots = result.value.lots
                val loaded = (page - 1) * pageSize + lots.size
                LoadResult.Page(
                    data = lots,
                    prevKey = null,
                    nextKey = if (lots.isEmpty() || loaded >= result.value.totalCount) null else page + 1,
                )
            }
            is AuthResult.Failure -> LoadResult.Error(LotsLoadException(result.error))
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Lot>): Int? = null
}

class LotsLoadException(val error: AuthError) : Exception("Failed to load lots: $error")
