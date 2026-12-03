package org.lazy.wanandroid.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class HotKey(
    val id: Int = 0,
    val name: String = "",
    val link: String = "",
    val order: Int = 0,
    val visible: Int = 1,
)
