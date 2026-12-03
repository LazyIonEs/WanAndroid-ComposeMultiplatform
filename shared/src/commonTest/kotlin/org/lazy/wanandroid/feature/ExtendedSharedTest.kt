package org.lazy.wanandroid.feature

import androidx.paging.PagingSource
import kotlinx.coroutines.test.runTest
import org.lazy.wanandroid.InMemorySessionStorage
import org.lazy.wanandroid.core.data.repository.SessionRepository
import org.lazy.wanandroid.core.data.source.ArticleService
import org.lazy.wanandroid.core.network.model.Article
import org.lazy.wanandroid.core.network.model.ArticleList
import org.lazy.wanandroid.core.network.model.AuthExpiredException
import org.lazy.wanandroid.core.network.model.CoinInfo
import org.lazy.wanandroid.core.network.model.CoinRankPage
import org.lazy.wanandroid.core.network.model.CoinRecord
import org.lazy.wanandroid.core.network.model.CoinRecordPage
import org.lazy.wanandroid.core.network.model.HotKey
import org.lazy.wanandroid.core.network.model.ProjectCategory
import org.lazy.wanandroid.core.network.model.UserInfo
import org.lazy.wanandroid.core.network.model.UserProfileResponse
import org.lazy.wanandroid.feature.coin.CoinHistoryPagingSource
import org.lazy.wanandroid.feature.coin.CoinRankPagingSource
import org.lazy.wanandroid.feature.collect.CollectPagingSource
import org.lazy.wanandroid.feature.search.SearchPagingSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ExtendedSharedTest {

    @Test
    fun searchPagingSourceStartsAtZeroAndDecodesHtml() = runTest {
        val service = FakeSharedFeatureService()
        val result = assertIs<PagingSource.LoadResult.Page<Int, Article>>(
            SearchPagingSource(service, "Compose").load(
                PagingSource.LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false)
            )
        )
        assertEquals(0, service.lastSearchPage)
        assertEquals("Compose UI", result.data.single().title)
        assertEquals(1, result.nextKey)
    }

    @Test
    fun collectPagingSourceMarksCollectedAndHandlesAuthExpiration() = runTest {
        val service = FakeSharedFeatureService()
        val page = assertIs<PagingSource.LoadResult.Page<Int, Article>>(
            CollectPagingSource(service) {}.load(
                PagingSource.LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false)
            )
        )
        assertTrue(page.data.single().collect == true)

        var expiredCalled = false
        service.throwAuthOnCollectList = true
        val error = assertIs<PagingSource.LoadResult.Error<Int, Article>>(
            CollectPagingSource(service) { expiredCalled = true }.load(
                PagingSource.LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false)
            )
        )
        assertTrue(expiredCalled)
        assertIs<AuthExpiredException>(error.throwable)
    }

    @Test
    fun coinPagingSourcesStartAtPageOne() = runTest {
        val service = FakeSharedFeatureService()
        val rank = assertIs<PagingSource.LoadResult.Page<Int, CoinInfo>>(
            CoinRankPagingSource(service).load(
                PagingSource.LoadParams.Refresh(key = null, loadSize = 30, placeholdersEnabled = false)
            )
        )
        assertEquals(1, service.lastRankPage)
        assertEquals("1", rank.data.single().rank)

        val history = assertIs<PagingSource.LoadResult.Page<Int, CoinRecord>>(
            CoinHistoryPagingSource(service) {}.load(
                PagingSource.LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false)
            )
        )
        assertEquals(1, service.lastHistoryPage)
        assertEquals(10, history.data.single().coinCount)
    }

    @Test
    fun sessionRepositoryPersistsHistoryRestoresSessionAndRollsBackCollectFailures() = runTest {
        val storage = InMemorySessionStorage()
        val service = FakeSharedFeatureService().apply { savedSession = true }
        val repo = SessionRepository(service, storage)

        repo.restoreSession()
        assertTrue(repo.state.value.isLoggedIn)
        assertEquals("Alice", repo.state.value.user?.nickname)
        assertEquals(setOf(10), repo.state.value.collectedIds)

        repo.addSearchHistory("Kotlin")
        repo.addSearchHistory("Compose")
        repo.addSearchHistory("Kotlin")
        assertEquals(listOf("Kotlin", "Compose"), repo.state.value.searchHistory)

        val reloaded = SessionRepository(service, storage)
        assertEquals(listOf("Kotlin", "Compose"), reloaded.state.value.searchHistory)

        service.failCollect = true
        assertTrue(repo.toggleCollect(20))
        assertFalse(20 in repo.state.value.collectedIds)

        service.failCollect = false
        assertTrue(repo.toggleCollect(20))
        assertTrue(20 in repo.state.value.collectedIds)

        repo.logout()
        assertNull(repo.state.value.user)
        assertTrue(repo.state.value.collectedIds.isEmpty())
    }
}

private class FakeSharedFeatureService : ArticleService {
    var savedSession = false
    var failCollect = false
    var throwAuthOnCollectList = false
    var lastSearchPage = -1
    var lastRankPage = -1
    var lastHistoryPage = -1

    override suspend fun articles(section: String, page: Int, categoryId: Int?) = emptyPage()
    override suspend fun topArticles(): List<Article> = emptyList()
    override suspend fun categories(): List<ProjectCategory> = emptyList()
    override suspend fun hotKeys(): List<HotKey> = listOf(HotKey(1, "Compose"))

    override suspend fun searchArticles(page: Int, keyword: String): ArticleList {
        lastSearchPage = page
        return ArticleList(
            curPage = 1,
            datas = listOf(Article(id = 1, link = "https://example.com/1", title = "<b>Compose</b> UI")),
            offset = 0,
            over = false,
            pageCount = 2,
            size = 20,
            total = 40,
        )
    }

    override suspend fun collectList(page: Int): ArticleList {
        if (throwAuthOnCollectList) throw AuthExpiredException("请先登录")
        return ArticleList(
            curPage = 1,
            datas = listOf(Article(id = 99, originId = 10, link = "https://example.com/10", title = "Saved")),
            offset = 0,
            over = true,
            pageCount = 1,
            size = 20,
            total = 1,
        )
    }

    override suspend fun collectArticle(articleId: Int) {
        if (failCollect) error("收藏失败")
    }

    override suspend fun uncollectOriginId(articleId: Int) = Unit

    override suspend fun hasSavedSession(): Boolean = savedSession

    override suspend fun userInfo(): UserProfileResponse = UserProfileResponse(
        coinInfo = CoinInfo(coinCount = 200, level = 2, rank = "15", userId = 1, username = "alice"),
        userInfo = UserInfo(id = 1, username = "alice", nickname = "Alice", collectIds = listOf(10)),
    )

    override suspend fun coinRank(page: Int): CoinRankPage {
        lastRankPage = page
        return CoinRankPage(
            curPage = 1,
            datas = listOf(CoinInfo(coinCount = 999, level = 10, rank = "1", userId = 2, username = "top")),
            over = true,
            pageCount = 1,
        )
    }

    override suspend fun coinHistory(page: Int): CoinRecordPage {
        lastHistoryPage = page
        return CoinRecordPage(
            curPage = 1,
            datas = listOf(CoinRecord(id = 1L, coinCount = 10, desc = "签到", reason = "签到")),
            over = true,
            pageCount = 1,
        )
    }

    private fun emptyPage() = ArticleList(0, emptyList(), 0, true, 0, 20, 0)
}
