package org.lazy.wanandroid.core.data.repository

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.lazy.wanandroid.SessionStorage
import org.lazy.wanandroid.core.data.source.ArticleService
import org.lazy.wanandroid.core.network.model.Article
import org.lazy.wanandroid.core.network.model.AuthExpiredException
import org.lazy.wanandroid.core.network.model.CoinInfo
import org.lazy.wanandroid.core.network.model.HotKey
import org.lazy.wanandroid.core.network.model.UserInfo
import org.lazy.wanandroid.feedErrorMessage
import org.lazy.wanandroid.toDisplayCollectedArticle
import org.lazy.wanandroid.toDisplayHotKey

data class SessionUiState(
    val user: UserInfo? = null,
    val coinInfo: CoinInfo? = null,
    val collectedIds: Set<Int> = emptySet(),
    val searchHistory: List<String> = emptyList(),
    val hotKeys: List<HotKey> = emptyList(),
    val restoring: Boolean = false,
) {
    val isLoggedIn: Boolean get() = user != null
}

class SessionRepository(
    private val service: ArticleService,
    private val storage: SessionStorage,
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val mutableState = MutableStateFlow(
        SessionUiState(searchHistory = readSearchHistory())
    )
    val state: StateFlow<SessionUiState> = mutableState.asStateFlow()

    private val mutableEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = mutableEvents.asSharedFlow()

    private val mutableCollectionVersion = MutableStateFlow(0)
    val collectionVersion: StateFlow<Int> = mutableCollectionVersion.asStateFlow()

    private val restoreMutex = Mutex()
    private var restoredOnce = false

    companion object {
        private const val SEARCH_HISTORY_KEY = "wanandroid_search_history_v1"
        private const val MAX_SEARCH_HISTORY = 12
    }

    suspend fun restoreSession() {
        restoreMutex.withLock {
            if (restoredOnce) return
            restoredOnce = true
            if (!service.hasSavedSession()) return
            mutableState.value = mutableState.value.copy(restoring = true)
            try {
                val profile = service.userInfo()
                mutableState.value = mutableState.value.copy(
                    user = profile.userInfo,
                    coinInfo = profile.coinInfo,
                    collectedIds = profile.userInfo?.collectIds?.toSet() ?: emptySet(),
                    restoring = false,
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: AuthExpiredException) {
                service.clearSavedSession()
                mutableState.value = mutableState.value.copy(
                    user = null,
                    coinInfo = null,
                    collectedIds = emptySet(),
                    restoring = false,
                )
            } catch (_: Exception) {
                mutableState.value = mutableState.value.copy(restoring = false)
            }
        }
    }

    suspend fun refreshUserInfo() {
        if (!state.value.isLoggedIn && !service.hasSavedSession()) return
        try {
            val profile = service.userInfo()
            mutableState.value = mutableState.value.copy(
                user = profile.userInfo ?: state.value.user,
                coinInfo = profile.coinInfo ?: state.value.coinInfo,
                collectedIds = profile.userInfo?.collectIds?.toSet() ?: state.value.collectedIds,
            )
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: AuthExpiredException) {
            handleAuthExpired()
        } catch (_: Exception) {
            // Keep existing profile snapshot when refresh fails.
        }
    }

    suspend fun login(username: String, password: String): Result<UserInfo> = runCatching {
        val user = service.login(username.trim(), password)
        val mergedIds = state.value.collectedIds + user.collectIds
        mutableState.value = mutableState.value.copy(
            user = user,
            collectedIds = mergedIds,
        )
        mutableCollectionVersion.value += 1
        refreshUserInfo()
        mutableEvents.tryEmit("欢迎回来，${user.nickname.ifBlank { user.username }}")
        user
    }

    suspend fun register(username: String, password: String, repassword: String): Result<UserInfo> = runCatching {
        val user = service.register(username.trim(), password, repassword)
        val mergedIds = state.value.collectedIds + user.collectIds
        mutableState.value = mutableState.value.copy(
            user = user,
            collectedIds = mergedIds,
        )
        mutableCollectionVersion.value += 1
        refreshUserInfo()
        mutableEvents.tryEmit("注册成功，欢迎加入")
        user
    }

    suspend fun logout() {
        try {
            service.logout()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // Local cookies are cleared in NetworkDataSource.logout().
        } finally {
            mutableState.value = mutableState.value.copy(
                user = null,
                coinInfo = null,
                collectedIds = emptySet(),
            )
            mutableCollectionVersion.value += 1
            mutableEvents.tryEmit("已退出登录")
        }
    }

    /** Returns false when user is not logged in so the UI can navigate to AuthNavKey. */
    suspend fun toggleCollect(articleId: Int): Boolean {
        if (!state.value.isLoggedIn) {
            mutableEvents.tryEmit("请先登录后再收藏")
            return false
        }
        val wasCollected = articleId in state.value.collectedIds
        val optimisticIds = if (wasCollected) {
            state.value.collectedIds - articleId
        } else {
            state.value.collectedIds + articleId
        }
        mutableState.value = mutableState.value.copy(collectedIds = optimisticIds)
        try {
            if (wasCollected) {
                service.uncollectOriginId(articleId)
            } else {
                service.collectArticle(articleId)
            }
            mutableCollectionVersion.value += 1
            mutableEvents.tryEmit(if (wasCollected) "已取消收藏" else "已收藏")
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: AuthExpiredException) {
            handleAuthExpired()
        } catch (error: Exception) {
            val rollback = if (wasCollected) {
                state.value.collectedIds + articleId
            } else {
                state.value.collectedIds - articleId
            }
            mutableState.value = mutableState.value.copy(collectedIds = rollback)
            mutableEvents.tryEmit(error.feedErrorMessage())
        }
        return true
    }

    suspend fun uncollectFromMine(id: Int, originId: Int): Boolean {
        return try {
            service.uncollectFromMine(id, originId)
            val targetId = if (originId > 0) originId else id
            mutableState.value = mutableState.value.copy(
                collectedIds = state.value.collectedIds - targetId,
            )
            mutableCollectionVersion.value += 1
            mutableEvents.tryEmit("已取消收藏")
            true
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: AuthExpiredException) {
            handleAuthExpired()
            false
        } catch (error: Exception) {
            mutableEvents.tryEmit(error.feedErrorMessage())
            false
        }
    }

    suspend fun collectExternal(title: String, author: String, link: String): Result<Article> {
        return try {
            val created = service.collectExternalArticle(title.trim(), author.trim(), link.trim())
                .toDisplayCollectedArticle()
            mutableCollectionVersion.value += 1
            mutableEvents.tryEmit("已添加到收藏")
            Result.success(created)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: AuthExpiredException) {
            handleAuthExpired()
            Result.failure(error)
        } catch (error: Exception) {
            mutableEvents.tryEmit(error.feedErrorMessage())
            Result.failure(error)
        }
    }

    suspend fun loadHotKeys(force: Boolean = false) {
        if (!force && state.value.hotKeys.isNotEmpty()) return
        try {
            val keys = service.hotKeys().map { it.toDisplayHotKey() }
            mutableState.value = mutableState.value.copy(hotKeys = keys)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // Keep existing hot keys.
        }
    }

    fun addSearchHistory(keyword: String) {
        val trimmed = keyword.trim()
        if (trimmed.isEmpty()) return
        val updated = (listOf(trimmed) + state.value.searchHistory.filterNot { it == trimmed })
            .take(MAX_SEARCH_HISTORY)
        writeSearchHistory(updated)
        mutableState.value = mutableState.value.copy(searchHistory = updated)
    }

    fun removeSearchHistory(keyword: String) {
        val updated = state.value.searchHistory.filterNot { it == keyword }
        writeSearchHistory(updated)
        mutableState.value = mutableState.value.copy(searchHistory = updated)
    }

    fun clearSearchHistory() {
        writeSearchHistory(emptyList())
        mutableState.value = mutableState.value.copy(searchHistory = emptyList())
    }

    suspend fun handleAuthExpired(notify: Boolean = true) {
        service.clearSavedSession()
        mutableState.value = mutableState.value.copy(
            user = null,
            coinInfo = null,
            collectedIds = emptySet(),
        )
        mutableCollectionVersion.value += 1
        if (notify) {
            mutableEvents.tryEmit("登录状态已过期，请重新登录")
        }
    }

    private fun readSearchHistory(): List<String> {
        val raw = storage.getString(SEARCH_HISTORY_KEY) ?: return emptyList()
        return runCatching { json.decodeFromString<List<String>>(raw) }.getOrDefault(emptyList())
    }

    private fun writeSearchHistory(items: List<String>) {
        if (items.isEmpty()) {
            storage.putString(SEARCH_HISTORY_KEY, null)
        } else {
            storage.putString(SEARCH_HISTORY_KEY, json.encodeToString(items))
        }
    }
}
