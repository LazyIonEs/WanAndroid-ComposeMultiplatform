package org.lazy.wanandroid

import kotlin.js.JsExport

@JsExport
class WanAndroidWebClient {
    private val client = WanAndroidClient()

    fun start() = client.start()
    fun refresh(section: String) = client.refresh(section)
    fun loadMore(section: String) = client.loadMore(section)
    fun selectProject(categoryId: Int) = client.selectProject(categoryId)

    fun loadHotKeys() = client.loadHotKeys()
    fun search(keyword: String) = client.search(keyword)
    fun loadMoreSearch() = client.loadMoreSearch()
    fun clearSearch() = client.clearSearch()
    fun removeSearchHistory(keyword: String) = client.removeSearchHistory(keyword)
    fun clearSearchHistory() = client.clearSearchHistory()

    fun login(username: String, password: String) = client.login(username, password)
    fun register(username: String, password: String, repassword: String) =
        client.register(username, password, repassword)
    fun logout() = client.logout()
    fun refreshUserInfo() = client.refreshUserInfo()
    fun clearAuthError() = client.clearAuthError()
    fun clearActionMessage() = client.clearActionMessage()

    fun toggleCollect(articleId: Int) = client.toggleCollect(articleId)
    fun refreshCollections() = client.refreshCollections()
    fun loadMoreCollections() = client.loadMoreCollections()
    fun uncollectFromMine(id: Int, originId: Int) = client.uncollectFromMine(id, originId)
    fun collectExternal(title: String, author: String, link: String) =
        client.collectExternal(title, author, link)

    fun refreshCoinRank() = client.refreshCoinRank()
    fun loadMoreCoinRank() = client.loadMoreCoinRank()
    fun refreshCoinHistory() = client.refreshCoinHistory()
    fun loadMoreCoinHistory() = client.loadMoreCoinHistory()

    fun watch(onState: (String) -> Unit): () -> Unit {
        val subscription = client.watch(onState)
        return { subscription.close() }
    }

    fun close() = client.close()
}
