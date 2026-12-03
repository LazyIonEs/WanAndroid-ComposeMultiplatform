package org.lazy.wanandroid

import java.util.prefs.Preferences

private class JvmSessionStorage : SessionStorage {
    private val prefs: Preferences = Preferences.userRoot().node("org.lazy.wanandroid.session")

    override fun getString(key: String): String? = prefs.get(key, null)

    override fun putString(key: String, value: String?) {
        if (value == null) {
            prefs.remove(key)
        } else {
            prefs.put(key, value)
        }
        prefs.flush()
    }
}

actual fun platformSessionStorage(): SessionStorage = JvmSessionStorage()
