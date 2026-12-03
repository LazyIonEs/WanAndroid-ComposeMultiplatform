package org.lazy.wanandroid

actual fun platformSessionStorage(): SessionStorage = InMemorySessionStorage()
