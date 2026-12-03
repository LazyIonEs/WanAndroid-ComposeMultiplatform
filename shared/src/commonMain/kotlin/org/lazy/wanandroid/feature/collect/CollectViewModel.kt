package org.lazy.wanandroid.feature.collect

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.lazy.wanandroid.core.data.repository.SessionRepository
import org.lazy.wanandroid.core.data.source.ArticleService
import org.lazy.wanandroid.core.data.source.NetworkDataSource
import org.lazy.wanandroid.core.network.model.Article

@OptIn(ExperimentalCoroutinesApi::class)
class CollectViewModel(
    private val service: ArticleService,
    private val sessionRepository: SessionRepository,
) : ViewModel() {
    val sessionState = sessionRepository.state
    private val removedCollectIds = MutableStateFlow<Set<Int>>(emptySet())
    private val refreshSignal = MutableStateFlow(0)
    private val mutableAdding = MutableStateFlow(false)
    val addingExternal = mutableAdding.asStateFlow()

    val articles: Flow<PagingData<Article>> = combine(
        sessionRepository.state.map { it.isLoggedIn }.distinctUntilChanged(),
        refreshSignal,
    ) { loggedIn, _ -> loggedIn }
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
                        CollectPagingSource(service) {
                            sessionRepository.handleAuthExpired()
                        }
                    },
                ).flow
            }
        }
        .cachedIn(viewModelScope)
        .combine(removedCollectIds) { pagingData, removed ->
            if (removed.isEmpty()) pagingData
            else pagingData.filter { it.id == null || it.id !in removed }
        }

    fun refresh() {
        removedCollectIds.value = emptySet()
        refreshSignal.value += 1
    }

    fun uncollect(article: Article) {
        val id = article.id ?: return
        val originId = article.originId ?: -1
        removedCollectIds.value = removedCollectIds.value + id
        viewModelScope.launch {
            val ok = sessionRepository.uncollectFromMine(id, originId)
            if (!ok) {
                removedCollectIds.value = removedCollectIds.value - id
            }
        }
    }

    fun addExternal(title: String, author: String, link: String, onSuccess: () -> Unit) {
        if (mutableAdding.value) return
        mutableAdding.value = true
        viewModelScope.launch {
            val result = sessionRepository.collectExternal(title, author, link)
            mutableAdding.value = false
            if (result.isSuccess) {
                refresh()
                onSuccess()
            }
        }
    }
}
