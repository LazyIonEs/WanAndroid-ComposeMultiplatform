package org.lazy.wanandroid.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class UserInfo(
    val id: Int = 0,
    val username: String = "",
    val nickname: String = "",
    val publicName: String = "",
    val email: String = "",
    val icon: String = "",
    val coinCount: Int = 0,
    val collectIds: List<Int> = emptyList(),
    val admin: Boolean = false,
    val type: Int = 0,
)

@Serializable
data class CoinInfo(
    val coinCount: Int = 0,
    val level: Int = 0,
    val nickname: String = "",
    // Server returns rank as a string (e.g. "1").
    val rank: String = "",
    val userId: Int = 0,
    val username: String = "",
)

@Serializable
data class UserProfileResponse(
    val coinInfo: CoinInfo? = null,
    val userInfo: UserInfo? = null,
)

@Serializable
data class CoinRecord(
    val id: Long = 0L,
    val coinCount: Int = 0,
    val date: Long = 0L,
    val desc: String = "",
    val reason: String = "",
    val type: Int = 1,
    val userId: Int = 0,
)

@Serializable
data class CoinRankPage(
    val curPage: Int = 1,
    val datas: List<CoinInfo> = emptyList(),
    val offset: Int = 0,
    val over: Boolean = true,
    val pageCount: Int = 0,
    val size: Int = 0,
    val total: Int = 0,
) {
    val hasMorePages: Boolean get() = !over && curPage < pageCount
}

@Serializable
data class CoinRecordPage(
    val curPage: Int = 1,
    val datas: List<CoinRecord> = emptyList(),
    val offset: Int = 0,
    val over: Boolean = true,
    val pageCount: Int = 0,
    val size: Int = 0,
    val total: Int = 0,
) {
    val hasMorePages: Boolean get() = !over && curPage < pageCount
}
