package org.lazy.wanandroid.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class BannerItem(
    val id: Int = 0,
    val title: String = "",
    val desc: String = "",
    val imagePath: String = "",
    val url: String = "",
    val isVisible: Int = 1,
    val order: Int = 0,
    val type: Int = 0,
)
