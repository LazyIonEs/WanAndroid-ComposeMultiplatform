package org.lazy.wanandroid.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import org.lazy.wanandroid.core.data.repository.SessionRepository
import org.lazy.wanandroid.core.data.source.ArticleService
import org.lazy.wanandroid.core.data.source.NetworkDataSource
import org.lazy.wanandroid.core.network.model.Article

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val service: ArticleService,
    private val sessionRepository: SessionRepository,
) : ViewModel() {
    private val mutableInput = MutableStateFlow("")
    val inputQuery = mutableInput.asStateFlow()

    private val submittedQuery = MutableStateFlow("")
    val activeQuery = submittedQuery.asStateFlow()

    val sessionState = sessionRepository.state

    val results: Flow<PagingData<Article>> = submittedQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                flowOf(PagingData.empty())
            } else {
                Pager(
                    config = PagingConfig(
                        pageSize = NetworkDataSource.NETWORK_PAGE_SIZE,
                        initialLoadSize = NetworkDataSource.NETWORK_PAGE_SIZE,
                        prefetchDistance = 5,
                        enablePlaceholders = false,
                    ),
                    pagingSourceFactory = { SearchPagingSource(service, query) },
                ).flow
            }
        }
        .cachedIn(viewModelScope)

    init {
        viewModelScope.launch {
            sessionRepository.loadHotKeys()
        }
    }

    fun updateInput(value: String) {
        mutableInput.value = value
        if (value.isBlank() && submittedQuery.value.isNotEmpty()) {
            submittedQuery.value = ""
        }
    }

    fun submitSearch(raw: String = mutableInput.value) {
        val trimmed = raw.trim()
        mutableInput.value = trimmed
        if (trimmed.isEmpty()) {
            submittedQuery.value = ""
            return
        }
        sessionRepository.addSearchHistory(trimmed)
        submittedQuery.value = trimmed
    }

    fun clearSearch() {
        mutableInput.value = ""
        submittedQuery.value = ""
    }

    fun removeHistory(keyword: String) {
        sessionRepository.removeSearchHistory(keyword)
    }

    fun clearHistory() {
        sessionRepository.clearSearchHistory()
    }

    fun toggleCollect(articleId: Int, onNeedAuth: () -> Unit) {
        viewModelScope.launch {
            if (!sessionRepository.toggleCollect(articleId)) {
                onNeedAuth()
            }
        }
    }
}
