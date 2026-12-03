package org.lazy.wanandroid

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.forms.FormDataContent
import io.ktor.http.Cookie
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.Url
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.lazy.wanandroid.core.data.source.ArticleService
import org.lazy.wanandroid.core.data.source.NetworkDataSource
import org.lazy.wanandroid.core.network.model.Article
import org.lazy.wanandroid.core.network.model.ArticleList
import org.lazy.wanandroid.core.network.model.AuthExpiredException
import org.lazy.wanandroid.core.network.model.BannerItem
import org.lazy.wanandroid.core.network.model.CoinInfo
import org.lazy.wanandroid.core.network.model.CoinRankPage
import org.lazy.wanandroid.core.network.model.CoinRecord
import org.lazy.wanandroid.core.network.model.CoinRecordPage
import org.lazy.wanandroid.core.network.model.HotKey
import org.lazy.wanandroid.core.network.model.ProjectCategory
import org.lazy.wanandroid.core.network.model.UserInfo
import org.lazy.wanandroid.core.network.model.UserProfileResponse
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ExtendedFeaturesTest {

    @Test
    fun persistentCookiesStoragePersistsMatchesAndClears() = runTest {
        var now = 1_000_000L
        val backing = InMemorySessionStorage()
        val first = PersistentCookiesStorage(backing) { now }
        first.addCookie(
            Url("https://wanandroid.com/user/login"),
            Cookie(
                name = "loginUserName",
                value = "alice",
                domain = ".wanandroid.com",
                path = "/",
                maxAge = 3600,
            ),
        )
        first.addCookie(
            Url("https://wanandroid.com/user/login"),
            Cookie(
                name = "shortLived",
                value = "temp",
                domain = "wanandroid.com",
                path = "/user",
                maxAge = 10,
            ),
        )

        val reloaded = PersistentCookiesStorage(backing) { now }
        assertTrue(reloaded.hasAuthCookies())
        assertEquals(2, reloaded.get(Url("https://www.wanandroid.com/user/lg/userinfo/json")).size)
        assertEquals(1, reloaded.get(Url("https://wanandroid.com/article/list/0/json")).size)

        now += 20_000L
        val afterExpiry = reloaded.get(Url("https://wanandroid.com/user/lg/userinfo/json"))
        assertEquals(listOf("loginUserName"), afterExpiry.map { it.name })

        reloaded.clear()
        assertFalse(reloaded.hasAuthCookies())
        assertTrue(reloaded.get(Url("https://wanandroid.com/user/lg/userinfo/json")).isEmpty())
    }

    @Test
    fun networkDataSourceHandlesExtendedEndpointsNullDataAndAuthExpiration() = runTest {
        val backing = InMemorySessionStorage()
        val cookieStorage = PersistentCookiesStorage(backing)
        cookieStorage.addCookie(
            Url("https://wanandroid.com/user/login"),
            Cookie(name = "loginUserName", value = "alice", domain = "wanandroid.com", path = "/"),
        )
        val requests = mutableListOf<String>()
        val client = HttpClient(MockEngine { request ->
            requests += "${request.method.value} ${request.url.encodedPath}"
            val body = when (request.url.encodedPath) {
                "/banner/json" -> """{"data":[{"id":1,"title":"&lt;b&gt;Banner&lt;/b&gt;","imagePath":"https://img","url":"https://u"}],"errorCode":0,"errorMsg":""}"""
                "/hotkey/json" -> """{"data":[{"id":6,"name":"面试"}],"errorCode":0,"errorMsg":""}"""
                "/article/query/0/json" -> {
                    assertEquals(HttpMethod.Post, request.method)
                    assertEquals("20", request.url.parameters["page_size"])
                    val form = request.body as FormDataContent
                    assertEquals("Compose", form.formData["k"])
                    """{"data":{"curPage":1,"datas":[{"id":11,"title":"Compose","link":"https://example.com/11"}],"offset":0,"over":true,"pageCount":1,"size":20,"total":1},"errorCode":0,"errorMsg":""}"""
                }
                "/user/login" -> {
                    val form = request.body as FormDataContent
                    assertEquals("alice", form.formData["username"])
                    """{"data":{"id":9,"username":"alice","nickname":"Alice","collectIds":[11,22]},"errorCode":0,"errorMsg":""}"""
                }
                "/user/lg/userinfo/json" -> """{"data":{"coinInfo":{"coinCount":520,"level":6,"rank":"12","userId":9,"username":"alice"},"userInfo":{"id":9,"username":"alice","nickname":"Alice","collectIds":[11]}},"errorCode":0,"errorMsg":""}"""
                "/lg/collect/11/json" -> """{"data":null,"errorCode":0,"errorMsg":""}"""
                "/lg/uncollect_originId/11/json" -> """{"data":null,"errorCode":0,"errorMsg":""}"""
                "/lg/uncollect/99/json" -> {
                    val form = request.body as FormDataContent
                    assertEquals("-1", form.formData["originId"])
                    """{"data":null,"errorCode":0,"errorMsg":""}"""
                }
                "/coin/rank/1/json" -> """{"data":{"curPage":1,"datas":[{"coinCount":999,"level":10,"rank":"1","userId":1,"username":"top"}],"offset":0,"over":true,"pageCount":1,"size":30,"total":1},"errorCode":0,"errorMsg":""}"""
                "/lg/coin/list/1/json" -> """{"data":{"curPage":1,"datas":[{"id":101,"coinCount":10,"date":1700000000000,"desc":"签到","reason":"签到"}],"offset":0,"over":true,"pageCount":1,"size":20,"total":1},"errorCode":0,"errorMsg":""}"""
                "/lg/collect/list/0/json" -> """{"data":null,"errorCode":-1001,"errorMsg":"请先登录！"}"""
                "/user/logout/json" -> """{"data":null,"errorCode":0,"errorMsg":""}"""
                else -> error("Unexpected ${request.url.encodedPath}")
            }
            respond(body, headers = headersOf(HttpHeaders.ContentType, "application/json"))
        }) {
            install(ContentNegotiation) { json(wireJson) }
        }
        try {
            val source = NetworkDataSource(client, "https://wanandroid.com/", cookieStorage)
            assertEquals(1, source.banners().size)
            assertEquals("面试", source.hotKeys().single().name)
            assertEquals(11, source.searchArticles(0, "Compose").datas.single().id)
            assertEquals(listOf(11, 22), source.login("alice", "123456").collectIds)
            assertEquals("12", source.userInfo().coinInfo?.rank)
            source.collectArticle(11)
            source.uncollectOriginId(11)
            source.uncollectFromMine(99, -1)
            assertEquals("1", source.coinRank(1).datas.single().rank)
            assertEquals(10, source.coinHistory(1).datas.single().coinCount)
            assertFailsWith<AuthExpiredException> { source.collectList(0) }
            source.logout()
            assertFalse(source.hasSavedSession())
        } finally {
            client.close()
        }
    }

    @Test
    fun feedStoreSupportsBannersSearchHistoryAuthCollectRollbackAndCoins() = runTest {
        var failCollect = false
        val storage = InMemorySessionStorage()
        val service = FakeExtendedService().apply {
            onCollect = { if (failCollect) error("收藏失败") }
        }
        val store = FeedStore(service, this, storage)

        store.refresh("home")
        store.loadHotKeys()
        runCurrent()
        assertEquals("Banner 1", store.state.value.banners.single().title)
        assertEquals("Kotlin", store.state.value.hotKeys.single().name)

        store.search("Compose")
        store.search("KMP")
        store.search("Compose")
        runCurrent()
        assertEquals(listOf("Compose", "KMP"), store.state.value.searchHistory)
        assertEquals(listOf(50), store.state.value.search.articles.map { it.id })

        // Guest collect prompts login.
        store.toggleCollect(1)
        assertEquals("请先登录后再收藏", store.state.value.actionMessage)
        store.clearActionMessage()

        store.login("alice", "secret123")
        runCurrent()
        assertEquals("alice", store.state.value.user?.username)
        assertEquals("5", store.state.value.coinInfo?.rank)
        assertTrue(store.state.value.home.articles.first().collect == true)

        // Optimistic collect rollback on error.
        failCollect = true
        store.toggleCollect(2)
        assertTrue(2 in store.state.value.collectedIds)
        runCurrent()
        assertFalse(2 in store.state.value.collectedIds)
        assertEquals("收藏失败", store.state.value.actionMessage)

        // Successful collect & uncollect from mine.
        failCollect = false
        store.toggleCollect(2)
        runCurrent()
        assertTrue(2 in store.state.value.collectedIds)

        store.refreshCollections()
        runCurrent()
        assertEquals(listOf(901), store.state.value.collections.articles.map { it.id })
        store.uncollectFromMine(901, 1)
        runCurrent()
        assertTrue(store.state.value.collections.articles.isEmpty())
        assertFalse(1 in store.state.value.collectedIds)

        // Coin rank & history.
        store.refreshCoinRank()
        store.refreshCoinHistory()
        runCurrent()
        assertEquals(listOf("1"), store.state.value.coinRank.items.map { it.rank })
        assertEquals(listOf(15), store.state.value.coinHistory.items.map { it.coinCount })

        store.logout()
        runCurrent()
        assertNull(store.state.value.user)
        assertTrue(store.state.value.collectedIds.isEmpty())
    }
}

private class FakeExtendedService : ArticleService {
    var onCollect: () -> Unit = {}

    override suspend fun articles(section: String, page: Int, categoryId: Int?) = ArticleList(
        curPage = 1,
        datas = listOf(
            Article(id = 1, link = "https://example.com/1", title = "A1"),
            Article(id = 2, link = "https://example.com/2", title = "A2"),
        ),
        offset = 0,
        over = true,
        pageCount = 1,
        size = 20,
        total = 2,
    )

    override suspend fun topArticles(): List<Article> = emptyList()
    override suspend fun categories(): List<ProjectCategory> = emptyList()
    override suspend fun banners(): List<BannerItem> = listOf(BannerItem(id = 1, title = "<b>Banner 1</b>", imagePath = "https://img/1", url = "https://example.com/b1"))
    override suspend fun hotKeys(): List<HotKey> = listOf(HotKey(id = 1, name = "<b>Kotlin</b>"))
    override suspend fun searchArticles(page: Int, keyword: String) = ArticleList(
        curPage = 1,
        datas = listOf(Article(id = 50, link = "https://example.com/50", title = keyword)),
        offset = 0,
        over = true,
        pageCount = 1,
        size = 20,
        total = 1,
    )

    override suspend fun login(username: String, password: String) =
        UserInfo(id = 1, username = username, nickname = "Alice", collectIds = listOf(1))

    override suspend fun userInfo() = UserProfileResponse(
        coinInfo = CoinInfo(coinCount = 300, level = 3, rank = "5", userId = 1, username = "alice"),
        userInfo = UserInfo(id = 1, username = "alice", nickname = "Alice", collectIds = listOf(1)),
    )

    override suspend fun collectArticle(articleId: Int) = onCollect()
    override suspend fun uncollectOriginId(articleId: Int) = Unit
    override suspend fun uncollectFromMine(id: Int, originId: Int) = Unit

    override suspend fun collectList(page: Int) = ArticleList(
        curPage = 1,
        datas = listOf(Article(id = 901, originId = 1, link = "https://example.com/1", title = "A1")),
        offset = 0,
        over = true,
        pageCount = 1,
        size = 20,
        total = 1,
    )

    override suspend fun coinRank(page: Int) = CoinRankPage(
        curPage = 1,
        datas = listOf(CoinInfo(coinCount = 999, level = 10, rank = "1", userId = 2, username = "king")),
        over = true,
        pageCount = 1,
    )

    override suspend fun coinHistory(page: Int) = CoinRecordPage(
        curPage = 1,
        datas = listOf(CoinRecord(id = 1L, coinCount = 15, desc = "每日签到", reason = "签到")),
        over = true,
        pageCount = 1,
    )
}
