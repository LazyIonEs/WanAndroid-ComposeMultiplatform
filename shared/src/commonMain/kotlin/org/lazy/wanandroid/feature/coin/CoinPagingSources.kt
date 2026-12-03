package org.lazy.wanandroid.feature.coin

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import org.lazy.wanandroid.core.data.source.ArticleService
import org.lazy.wanandroid.core.network.model.AuthExpiredException
import org.lazy.wanandroid.core.network.model.CoinInfo
import org.lazy.wanandroid.core.network.model.CoinRecord

internal class CoinRankPagingSource(
    private val service: ArticleService,
) : PagingSource<Int, CoinInfo>() {
    override fun getRefreshKey(state: PagingState<Int, CoinInfo>): Int = 1

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, CoinInfo> {
        val page = params.key ?: 1
        return try {
            val response = service.coinRank(page)
            currentCoroutineContext().ensureActive()
            if (invalid) return LoadResult.Invalid()

            LoadResult.Page(
                data = response.datas,
                prevKey = null,
                nextKey = if (response.hasMorePages) page + 1 else null,
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            currentCoroutineContext().ensureActive()
            LoadResult.Error(error)
        }
    }
}

internal class CoinHistoryPagingSource(
    private val service: ArticleService,
    private val onAuthExpired: suspend () -> Unit,
) : PagingSource<Int, CoinRecord>() {
    override fun getRefreshKey(state: PagingState<Int, CoinRecord>): Int = 1

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, CoinRecord> {
        val page = params.key ?: 1
        return try {
            val response = service.coinHistory(page)
            currentCoroutineContext().ensureActive()
            if (invalid) return LoadResult.Invalid()

            LoadResult.Page(
                data = response.datas,
                prevKey = null,
                nextKey = if (response.hasMorePages) page + 1 else null,
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (expired: AuthExpiredException) {
            onAuthExpired()
            LoadResult.Error(expired)
        } catch (error: Exception) {
            currentCoroutineContext().ensureActive()
            LoadResult.Error(error)
        }
    }
}
