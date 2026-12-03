package org.lazy.wanandroid.feature.coin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import org.lazy.wanandroid.core.data.repository.SessionRepository
import org.lazy.wanandroid.core.data.source.ArticleService
import org.lazy.wanandroid.core.data.source.NetworkDataSource
import org.lazy.wanandroid.core.network.model.CoinInfo
import org.lazy.wanandroid.core.network.model.CoinRecord

@OptIn(ExperimentalCoroutinesApi::class)
class CoinViewModel(
    private val service: ArticleService,
    private val sessionRepository: SessionRepository,
) : ViewModel() {
    val sessionState = sessionRepository.state

    val rankItems: Flow<PagingData<CoinInfo>> = Pager(
        config = PagingConfig(
            pageSize = 30,
            initialLoadSize = 30,
            prefetchDistance = 5,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = { CoinRankPagingSource(service) },
    ).flow.cachedIn(viewModelScope)

    val historyItems: Flow<PagingData<CoinRecord>> = sessionRepository.state
        .map { it.isLoggedIn }
        .distinctUntilChanged()
        .flatMapLatest { loggedIn ->
            if (!loggedIn) {
                flowOf(PagingData.empty())
            } else {
                Pager(
                    config = PagingConfig(
                        pageSize = NetworkDataSource.NETWORK_PAGE_SIZE,
                        initialLoadSize = NetworkDataSource.NETWORK_PAGE_SIZE,
                        prefetchDistance = 5,
                        enablePlaceholders = false,
                    ),
                    pagingSourceFactory = {
                        CoinHistoryPagingSource(service) {
                            sessionRepository.handleAuthExpired()
                        }
                    },
                ).flow
            }
        }
        .cachedIn(viewModelScope)
}
