package org.lazy.wanandroid.feature.coin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import org.koin.compose.viewmodel.koinViewModel
import org.lazy.wanandroid.core.network.model.CoinInfo
import org.lazy.wanandroid.core.network.model.CoinRecord
import org.lazy.wanandroid.feature.ui.FeedError
import org.lazy.wanandroid.feature.ui.FeedLoadingIndicator
import org.lazy.wanandroid.feature.ui.FeedPlaceholder
import org.lazy.wanandroid.feature.ui.FeedRefreshContainer
import org.lazy.wanandroid.feature.ui.FeedSectionHeading
import org.lazy.wanandroid.feature.ui.FeedVerticalScrollbar
import org.lazy.wanandroid.feedErrorMessage
import org.lazy.wanandroid.theme.WanAccents

@Composable
fun CoinRankScreen(
    initialTab: Int = 0,
    onOpenAuth: () -> Unit,
    viewModel: CoinViewModel = koinViewModel(),
) {
    var selectedTab by rememberSaveable { mutableStateOf(initialTab.coerceIn(0, 1)) }
    val session by viewModel.sessionState.collectAsStateWithLifecycle()
    val rankItems = viewModel.rankItems.collectAsLazyPagingItems()
    val historyItems = viewModel.historyItems.collectAsLazyPagingItems()

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
            SingleChoiceSegmentedButtonRow(Modifier.widthIn(max = 520.dp).fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                ) {
                    Text("全站排行")
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                ) {
                    Text("我的明细")
                }
            }
        }

        if (selectedTab == 0) {
            val refresh = rankItems.loadState.refresh
            val append = rankItems.loadState.append
            val empty = rankItems.itemCount == 0
            val refreshError = (refresh as? LoadState.Error)?.error?.feedErrorMessage()
            val appendError = (append as? LoadState.Error)?.error?.feedErrorMessage()

            Box(Modifier.weight(1f).fillMaxWidth()) {
                FeedRefreshContainer(
                    isRefreshing = !empty && refresh is LoadState.Loading,
                    onRefresh = { rankItems.refresh() },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        val rankListState = rememberLazyListState()
                        LazyColumn(
                            state = rankListState,
                            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
                            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 92.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            when {
                                empty && refresh is LoadState.Loading -> item { FeedLoadingIndicator() }
                                empty -> item {
                                    FeedPlaceholder(
                                        title = if (refreshError != null) "排行榜加载失败" else "暂无排行数据",
                                        message = refreshError ?: "稍后再来查看全站积分榜。",
                                        loading = false,
                                        onRetry = refreshError?.let { { rankItems.retry() } },
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 320.dp),
                                    )
                                }
                                else -> {
                                    if (refreshError != null) {
                                        item { FeedError(refreshError) { rankItems.retry() } }
                                    }
                                    if (rankItems.itemCount >= 3) {
                                        val topThree = listOfNotNull(rankItems[0], rankItems[1], rankItems[2])
                                        if (topThree.size == 3) {
                                            item(key = "podium") {
                                                PodiumRow(topThree)
                                            }
                                        }
                                    }
                                    item(key = "rank-heading") {
                                        FeedSectionHeading("榜单详情", "已载入 ${rankItems.itemCount} 名")
                                    }
                                    val startIndex = if (rankItems.itemCount >= 3) 3 else 0
                                    items(count = (rankItems.itemCount - startIndex).coerceAtLeast(0)) { offset ->
                                        val index = startIndex + offset
                                        rankItems[index]?.let { info ->
                                            CoinRankRow(info)
                                        }
                                    }
                                    item {
                                        when {
                                            appendError != null -> FeedError("加载更多失败：$appendError") { rankItems.retry() }
                                            append is LoadState.Loading -> Row(
                                                Modifier.fillMaxWidth().padding(18.dp),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                                                Text("正在加载更多", style = MaterialTheme.typography.bodySmall)
                                            }
                                            append.endOfPaginationReached -> Text(
                                                "已展示全部榜单",
                                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                                textAlign = TextAlign.Center,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        FeedVerticalScrollbar(listState = rankListState)
                    }
                }

                session.coinInfo?.let { myCoin ->
                    ElevatedCard(
                        modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp).widthIn(max = 720.dp).fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    ) {
                        ListItem(
                            leadingContent = { Icon(Icons.Rounded.Stars, null, tint = MaterialTheme.colorScheme.primary) },
                            headlineContent = { Text("我的当前排名 · 第 ${myCoin.rank.ifBlank { "--" }} 名") },
                            supportingContent = { Text("Lv.${myCoin.level} · 总积分 ${myCoin.coinCount}") },
                            trailingContent = { FilledTonalButton(onClick = { selectedTab = 1 }) { Text("明细") } },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        )
                    }
                }
            }
        } else {
            if (!session.isLoggedIn) {
                Box(Modifier.weight(1f).fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, null, Modifier.size(48.dp), tint = WanAccents.Gold)
                        Text("登录后查看积分明细", style = MaterialTheme.typography.titleMedium)
                        Text("每日签到、分享好文章都能积累社区积分。", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(onClick = onOpenAuth, shape = RoundedCornerShape(16.dp)) { Text("立即登录") }
                    }
                }
            } else {
                val refresh = historyItems.loadState.refresh
                val append = historyItems.loadState.append
                val empty = historyItems.itemCount == 0
                val refreshError = (refresh as? LoadState.Error)?.error?.feedErrorMessage()
                val appendError = (append as? LoadState.Error)?.error?.feedErrorMessage()

                FeedRefreshContainer(
                    isRefreshing = !empty && refresh is LoadState.Loading,
                    onRefresh = { historyItems.refresh() },
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        val historyListState = rememberLazyListState()
                        LazyColumn(
                            state = historyListState,
                            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
                            contentPadding = PaddingValues(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            session.coinInfo?.let { info ->
                                item(key = "my-summary") {
                                    Card(
                                        shape = RoundedCornerShape(22.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                    ) {
                                        ListItem(
                                            headlineContent = {
                                                Text(
                                                    "${info.coinCount}",
                                                    style = MaterialTheme.typography.headlineMedium,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            },
                                            overlineContent = { Text("当前积分") },
                                            trailingContent = {
                                                Badge(
                                                    containerColor = MaterialTheme.colorScheme.primary,
                                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                                ) {
                                                    Text(
                                                        "Lv.${info.level} · 第${info.rank.ifBlank { "--" }}名",
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    )
                                                }
                                            },
                                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                        )
                                    }
                                }
                            }
                            when {
                                empty && refresh is LoadState.Loading -> item { FeedLoadingIndicator() }
                                empty -> item {
                                    FeedPlaceholder(
                                        title = if (refreshError != null) "明细加载失败" else "暂无积分记录",
                                        message = refreshError ?: "签到或参与社区互动即可获取积分。",
                                        loading = false,
                                        onRetry = refreshError?.let { { historyItems.retry() } },
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 280.dp),
                                    )
                                }
                                else -> {
                                    if (refreshError != null) item { FeedError(refreshError) { historyItems.retry() } }
                                    items(count = historyItems.itemCount) { index ->
                                        historyItems[index]?.let { record ->
                                            CoinRecordRow(record)
                                        }
                                    }
                                    item {
                                        when {
                                            appendError != null -> FeedError("加载更多失败：$appendError") { historyItems.retry() }
                                            append is LoadState.Loading -> Row(
                                                Modifier.fillMaxWidth().padding(18.dp),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                                                Text("正在加载更多", style = MaterialTheme.typography.bodySmall)
                                            }
                                            append.endOfPaginationReached -> Text(
                                                "已加载全部积分记录",
                                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                                textAlign = TextAlign.Center,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        FeedVerticalScrollbar(listState = historyListState)
                    }
                }
            }
        }
    }
}

@Composable
private fun PodiumRow(topThree: List<CoinInfo>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        PodiumCardItem(topThree[1], place = 2, accent = WanAccents.Silver, modifier = Modifier.weight(1f))
        PodiumCardItem(topThree[0], place = 1, accent = WanAccents.Gold, modifier = Modifier.weight(1.1f), elevated = true)
        PodiumCardItem(topThree[2], place = 3, accent = WanAccents.Bronze, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun PodiumCardItem(
    info: CoinInfo,
    place: Int,
    accent: Color,
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
) {
    val name = info.nickname.ifBlank { info.username }.ifBlank { "匿名" }
    ElevatedCard(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = if (elevated) 18.dp else 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = "第 $place 名",
                tint = accent,
                modifier = Modifier.size(if (elevated) 28.dp else 22.dp),
            )
            Badge(containerColor = accent, contentColor = Color.White) {
                Text("#$place", modifier = Modifier.padding(horizontal = 4.dp))
            }
            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${info.coinCount}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
            Text(
                text = "Lv.${info.level}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CoinRankRow(info: CoinInfo) {
    val name = info.nickname.ifBlank { info.username }.ifBlank { "匿名开发者" }
    OutlinedCard(shape = RoundedCornerShape(18.dp)) {
        ListItem(
            leadingContent = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = info.rank.ifBlank { "-" },
                        modifier = Modifier.widthIn(min = 24.dp),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Icon(
                        Icons.Outlined.AccountCircle,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            },
            headlineContent = {
                Text(name, maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            supportingContent = { Text("Lv.${info.level}") },
            trailingContent = {
                Text(
                    text = "${info.coinCount} 积分",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        )
    }
}

@Composable
private fun CoinRecordRow(record: CoinRecord) {
    OutlinedCard(shape = RoundedCornerShape(18.dp)) {
        ListItem(
            headlineContent = { Text(record.reason.ifBlank { "积分变动" }) },
            supportingContent = record.desc.takeIf { it.isNotBlank() }?.let { desc ->
                { Text(desc) }
            },
            trailingContent = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary,
                ) {
                    Text("+${record.coinCount}", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        )
    }
}
