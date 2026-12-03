package org.lazy.wanandroid

import platform.Foundation.NSUserDefaults

private class IosSessionStorage : SessionStorage {
    private val defaults: NSUserDefaults = NSUserDefaults.standardUserDefaults

    override fun getString(key: String): String? = defaults.stringForKey(key)

    override fun putString(key: String, value: String?) {
        if (value == null) {
            defaults.removeObjectForKey(key)
        } else {
            defaults.setObject(value, forKey = key)
        }
    }
}

actual fun platformSessionStorage(): SessionStorage = IosSessionStorage()
