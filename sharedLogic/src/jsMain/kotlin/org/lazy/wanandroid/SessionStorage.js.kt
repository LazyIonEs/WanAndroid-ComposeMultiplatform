package org.lazy.wanandroid

private fun hasBrowserLocalStorage(): Boolean =
    js("typeof window !== 'undefined' && typeof window.localStorage !== 'undefined'") as Boolean

private class BrowserSessionStorage : SessionStorage {
    private val fallback = InMemorySessionStorage()

    override fun getString(key: String): String? {
        return try {
            js("window.localStorage.getItem(key)") as? String
        } catch (_: Throwable) {
            fallback.getString(key)
        }
    }

    override fun putString(key: String, value: String?) {
        try {
            if (value == null) {
                js("window.localStorage.removeItem(key)")
            } else {
                js("window.localStorage.setItem(key, value)")
            }
        } catch (_: Throwable) {
            fallback.putString(key, value)
        }
    }
}

actual fun platformSessionStorage(): SessionStorage =
    if (hasBrowserLocalStorage()) BrowserSessionStorage() else InMemorySessionStorage()
