package org.lazy.wanandroid.core.data.source

import com.russhwolf.settings.ObservableSettings
import org.lazy.wanandroid.SessionStorage

class SettingsSessionStorage(
    private val settings: ObservableSettings,
) : SessionStorage {
    override fun getString(key: String): String? = settings.getStringOrNull(key)

    override fun putString(key: String, value: String?) {
        if (value == null) {
            settings.remove(key)
        } else {
            settings.putString(key, value)
        }
    }
}
