package org.lazy.wanandroid.feature.collect

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import org.koin.compose.viewmodel.koinViewModel
import org.lazy.wanandroid.core.network.model.Article
import org.lazy.wanandroid.feature.ui.ArticleCard
import org.lazy.wanandroid.feature.ui.FeedError
import org.lazy.wanandroid.feature.ui.FeedLoadingIndicator
import org.lazy.wanandroid.feature.ui.FeedPlaceholder
import org.lazy.wanandroid.feature.ui.FeedRefreshContainer
import org.lazy.wanandroid.feature.ui.FeedSectionHeading
import org.lazy.wanandroid.feature.ui.FeedVerticalScrollbar
import org.lazy.wanandroid.feedErrorMessage
import org.lazy.wanandroid.feedKey

@Composable
fun CollectScreen(
    onTopicClick: (Article) -> Unit,
    onOpenAuth: () -> Unit,
    viewModel: CollectViewModel = koinViewModel(),
) {
    val session by viewModel.sessionState.collectAsStateWithLifecycle()
    val addingExternal by viewModel.addingExternal.collectAsStateWithLifecycle()
    val articles = viewModel.articles.collectAsLazyPagingItems()
    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog) {
        AddExternalCollectDialog(
            submitting = addingExternal,
            onDismiss = { showAddDialog = false },
            onConfirm = { title, author, link ->
                viewModel.addExternal(title, author, link) {
                    showAddDialog = false
                }
            },
        )
    }

    if (!session.isLoggedIn) {
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Icon(
                    Icons.Rounded.FavoriteBorder,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text("登录后查看收藏文章", style = MaterialTheme.typography.titleMedium)
                Text(
                    "登录玩 Android 账号，随时保存和回顾你感兴趣的技术文章。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(onClick = onOpenAuth, shape = RoundedCornerShape(16.dp)) {
                    Text("立即登录")
                }
            }
        }
        return
    }

    val refresh = articles.loadState.refresh
    val append = articles.loadState.append
    val empty = articles.itemCount == 0
    val refreshError = (refresh as? LoadState.Error)?.error?.feedErrorMessage()
    val appendError = (append as? LoadState.Error)?.error?.feedErrorMessage()

    Box(Modifier.fillMaxSize()) {
        FeedRefreshContainer(
            isRefreshing = !empty && refresh is LoadState.Loading,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                val listState = rememberLazyListState()
                LazyColumn(
                    state = listState,
                    modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    when {
                        empty && refresh is LoadState.Loading -> item(key = "loading") {
                            FeedLoadingIndicator()
                        }
                        empty -> item(key = "empty") {
                            FeedPlaceholder(
                                title = if (refreshError != null) "加载收藏失败" else "还没有收藏文章",
                                message = refreshError ?: "点击文章卡片右下角爱心，或点击右下角添加站外链接。",
                                loading = false,
                                onRetry = refreshError?.let { { articles.retry() } },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 320.dp),
                            )
                        }
                        else -> {
                            item(key = "heading") {
                                FeedSectionHeading("全部收藏", "已载入 ${articles.itemCount} 篇")
                            }
                            if (refreshError != null) {
                                item(key = "refresh-error") {
                                    FeedError(refreshError) { articles.retry() }
                                }
                            }
                            items(count = articles.itemCount, key = articles.itemKey { it.feedKey }) { index ->
                                articles[index]?.let { item ->
                                    ArticleCard(
                                        article = item,
                                        isProject = false,
                                        isCollected = true,
                                        onTopicClick = onTopicClick,
                                        onToggleCollect = { clicked -> viewModel.uncollect(clicked) },
                                    )
                                }
                            }
                            item(key = "pagination") {
                                when {
                                    appendError != null -> FeedError("加载更多失败：$appendError") { articles.retry() }
                                    append is LoadState.Loading -> Row(
                                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                                        Text("正在加载更多", style = MaterialTheme.typography.bodySmall)
                                    }
                                    append.endOfPaginationReached -> Text(
                                        "已加载全部收藏",
                                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
                FeedVerticalScrollbar(listState = listState)
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "收藏站外文章")
        }
    }
}

@Composable
private fun AddExternalCollectDialog(
    submitting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (title: String, author: String, link: String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var link by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!submitting) onDismiss() },
        title = { Text("收藏站外文章") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; error = null },
                    label = { Text("标题") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("作者（选填）") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = link,
                    onValueChange = { link = it; error = null },
                    label = { Text("文章链接 (https://...)") },
                    singleLine = true,
                )
                if (error != null) {
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !submitting,
                onClick = {
                    val cleanTitle = title.trim()
                    val cleanLink = link.trim()
                    if (cleanTitle.isEmpty()) {
                        error = "请输入标题"
                    } else if (!cleanLink.startsWith("http://") && !cleanLink.startsWith("https://")) {
                        error = "请输入有效的 http/https 链接"
                    } else {
                        onConfirm(cleanTitle, author.trim(), cleanLink)
                    }
                },
            ) {
                Text(if (submitting) "保存中…" else "收藏")
            }
        },
        dismissButton = {
            TextButton(enabled = !submitting, onClick = onDismiss) { Text("取消") }
        },
    )
}
