package org.lazy.wanandroid.feature.search

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import org.lazy.wanandroid.core.data.source.ArticleService
import org.lazy.wanandroid.core.network.model.Article
import org.lazy.wanandroid.feedKey
import org.lazy.wanandroid.hasMorePages
import org.lazy.wanandroid.toDisplayArticle

internal class SearchPagingSource(
    private val service: ArticleService,
    private val keyword: String,
) : PagingSource<Int, Article>() {
    private val pageKeys = mutableMapOf<Int, Set<String>>()

    override fun getRefreshKey(state: PagingState<Int, Article>): Int = 0

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Article> {
        val page = params.key ?: 0
        return try {
            val response = service.searchArticles(page, keyword)
            currentCoroutineContext().ensureActive()
            if (invalid) return LoadResult.Invalid()

            if (params is LoadParams.Refresh) pageKeys.clear()
            val previousKeys = pageKeys.filterKeys { it != page }.values.flatten().toSet()
            val articles = response.datas
                .map { it.toDisplayArticle() }
                .distinctBy { it.feedKey }
                .filterNot { it.feedKey in previousKeys }
            pageKeys[page] = articles.map { it.feedKey }.toSet()

            LoadResult.Page(
                data = articles,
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
