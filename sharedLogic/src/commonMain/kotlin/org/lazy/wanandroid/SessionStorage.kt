package org.lazy.wanandroid

interface SessionStorage {
    fun getString(key: String): String?
    fun putString(key: String, value: String?)
}

class InMemorySessionStorage : SessionStorage {
    private val store = mutableMapOf<String, String>()

    override fun getString(key: String): String? = store[key]

    override fun putString(key: String, value: String?) {
        if (value == null) {
            store.remove(key)
        } else {
            store[key] = value
        }
    }
}

expect fun platformSessionStorage(): SessionStorage
