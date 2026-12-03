package org.lazy.wanandroid

import io.ktor.client.plugins.cookies.CookiesStorage
import io.ktor.http.Cookie
import io.ktor.http.CookieEncoding
import io.ktor.http.Url
import io.ktor.util.date.GMTDate
import io.ktor.util.date.getTimeMillis
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString

@Serializable
internal data class StoredCookie(
    val name: String,
    val value: String,
    val domain: String,
    val path: String = "/",
    val expiresMillis: Long? = null,
    val secure: Boolean = false,
    val httpOnly: Boolean = false,
)

class PersistentCookiesStorage(
    private val storage: SessionStorage,
    private val nowMillis: () -> Long = { getTimeMillis() },
) : CookiesStorage {
    private val mutex = Mutex()
    private var loaded = false
    private val cookies = mutableListOf<StoredCookie>()

    companion object {
        private const val COOKIES_KEY = "wanandroid_cookies_v1"
    }

    override suspend fun get(requestUrl: Url): List<Cookie> = mutex.withLock {
        ensureLoaded()
        val now = nowMillis()
        val removedExpired = cookies.removeAll { it.isExpired(now) }
        if (removedExpired) persist()

        val host = requestUrl.host.lowercase()
        val requestPath = requestUrl.encodedPath.ifEmpty { "/" }
        cookies.filter { it.matches(host, requestPath) }.map { it.toKtorCookie() }
    }

    override suspend fun addCookie(requestUrl: Url, cookie: Cookie): Unit = mutex.withLock {
        ensureLoaded()
        val name = cookie.name
        if (name.isBlank()) return@withLock

        val now = nowMillis()
        val domain = (cookie.domain ?: requestUrl.host).trim().trimStart('.').lowercase()
        val path = cookie.path?.takeIf { it.isNotBlank() } ?: "/"
        val maxAge = cookie.maxAge
        val expiresMillis = when {
            maxAge != null && maxAge <= 0 -> -1L
            maxAge != null -> now + maxAge * 1000L
            else -> cookie.expires?.timestamp
        }

        cookies.removeAll { it.name == name && it.domain == domain && it.path == path }
        if (expiresMillis == null || expiresMillis > now) {
            cookies += StoredCookie(
                name = name,
                value = cookie.value,
                domain = domain,
                path = path,
                expiresMillis = expiresMillis,
                secure = cookie.secure,
                httpOnly = cookie.httpOnly,
            )
        }
        cookies.removeAll { it.isExpired(now) }
        persist()
    }

    suspend fun hasAuthCookies(): Boolean = mutex.withLock {
        ensureLoaded()
        val now = nowMillis()
        val removedExpired = cookies.removeAll { it.isExpired(now) }
        if (removedExpired) persist()
        cookies.any { cookie ->
            val nameMatch = cookie.name == "loginUserName" ||
                cookie.name == "token_pass" ||
                cookie.name == "loginUserName_wanandroid_com" ||
                cookie.name == "token_pass_wanandroid_com"
            val domainMatch = cookie.domain == "wanandroid.com" || cookie.domain.endsWith(".wanandroid.com")
            cookie.value.isNotBlank() && (nameMatch || domainMatch)
        }
    }

    suspend fun clear() = mutex.withLock {
        loaded = true
        cookies.clear()
        storage.putString(COOKIES_KEY, null)
    }

    override fun close() = Unit

    private fun ensureLoaded() {
        if (loaded) return
        loaded = true
        val raw = storage.getString(COOKIES_KEY) ?: return
        runCatching {
            wireJson.decodeFromString<List<StoredCookie>>(raw)
        }.getOrNull()?.let { decoded ->
            cookies.clear()
            cookies += decoded
        }
    }

    private fun persist() {
        if (cookies.isEmpty()) {
            storage.putString(COOKIES_KEY, null)
        } else {
            storage.putString(COOKIES_KEY, wireJson.encodeToString(cookies))
        }
    }

    private fun StoredCookie.isExpired(now: Long): Boolean = expiresMillis != null && expiresMillis <= now

    private fun StoredCookie.matches(host: String, requestPath: String): Boolean {
        val domainMatches = host == domain || host.endsWith(".$domain")
        val pathMatches = requestPath.startsWith(path)
        return domainMatches && pathMatches
    }

    private fun StoredCookie.toKtorCookie(): Cookie = Cookie(
        name = name,
        value = value,
        encoding = CookieEncoding.RAW,
        domain = domain,
        path = path,
        expires = expiresMillis?.let { GMTDate(it) },
        secure = secure,
        httpOnly = httpOnly,
    )
}
