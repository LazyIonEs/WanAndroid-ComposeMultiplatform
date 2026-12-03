package org.lazy.wanandroid.feature.search

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import org.koin.compose.viewmodel.koinViewModel
import org.lazy.wanandroid.LocalIsDesktopLayout
import org.lazy.wanandroid.collectArticleId
import org.lazy.wanandroid.core.network.model.Article
import org.lazy.wanandroid.feature.ui.ArticleCard
import org.lazy.wanandroid.feature.ui.FeedError
import org.lazy.wanandroid.feature.ui.FeedLoadingIndicator
import org.lazy.wanandroid.feature.ui.FeedPlaceholder
import org.lazy.wanandroid.feature.ui.FeedSectionHeading
import org.lazy.wanandroid.feature.ui.FeedVerticalScrollbar
import org.lazy.wanandroid.feedErrorMessage
import org.lazy.wanandroid.feedKey
import org.lazy.wanandroid.theme.WanAccents

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onBack: () -> Unit,
    onTopicClick: (Article) -> Unit,
    onOpenAuth: () -> Unit,
    viewModel: SearchViewModel = koinViewModel(),
) {
    val isDesktop = LocalIsDesktopLayout.current
    val inputQuery by viewModel.inputQuery.collectAsStateWithLifecycle()
    val activeQuery by viewModel.activeQuery.collectAsStateWithLifecycle()
    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    val results = viewModel.results.collectAsLazyPagingItems()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val idleListState = rememberLazyListState()
    val resultsListState = rememberLazyListState()

    if (isDesktop) {
        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }
    }

    Column(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            SearchBarDefaults.InputField(
                query = inputQuery,
                onQueryChange = viewModel::updateInput,
                onSearch = {
                    keyboardController?.hide()
                    viewModel.submitSearch(it)
                },
                expanded = false,
                onExpandedChange = {},
                modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth().focusRequester(focusRequester),
                placeholder = { Text("搜索文章、作者或关键词", maxLines = 1) },
                leadingIcon = {
                    if (isDesktop) {
                        Icon(Icons.Rounded.Search, contentDescription = null)
                    } else {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回")
                        }
                    }
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (inputQuery.isNotEmpty()) {
                            IconButton(onClick = viewModel::clearSearch) {
                                Icon(Icons.Rounded.Close, contentDescription = "清除")
                            }
                        }
                        IconButton(
                            onClick = {
                                keyboardController?.hide()
                                viewModel.submitSearch()
                            }
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = "搜索")
                        }
                    }
                },
            )
        }

        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            if (activeQuery.isBlank()) {
                LazyColumn(
                    state = idleListState,
                    modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    if (sessionState.hotKeys.isNotEmpty()) {
                        item(key = "hotkeys") {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                FeedSectionHeading("搜索热词", "热门技术方向")
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    sessionState.hotKeys.forEachIndexed { index, hotKey ->
                                        val isHotTop = index < 3
                                        SuggestionChip(
                                            onClick = {
                                                keyboardController?.hide()
                                                viewModel.submitSearch(hotKey.name)
                                            },
                                            label = { Text(hotKey.name) },
                                            icon = if (isHotTop) {
                                                {
                                                    Icon(
                                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(SuggestionChipDefaults.IconSize),
                                                        tint = WanAccents.HotOrange,
                                                    )
                                                }
                                            } else null,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (sessionState.searchHistory.isNotEmpty()) {
                        item(key = "history") {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("最近搜索", style = MaterialTheme.typography.titleMedium)
                                    TextButton(onClick = viewModel::clearHistory) {
                                        Icon(Icons.Rounded.DeleteOutline, null, Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("清空")
                                    }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    sessionState.searchHistory.forEach { keyword ->
                                        InputChip(
                                            selected = false,
                                            onClick = {
                                                keyboardController?.hide()
                                                viewModel.submitSearch(keyword)
                                            },
                                            label = { Text(keyword) },
                                            leadingIcon = {
                                                Icon(Icons.Rounded.History, null, Modifier.size(InputChipDefaults.IconSize))
                                            },
                                            trailingIcon = {
                                                IconButton(
                                                    onClick = { viewModel.removeHistory(keyword) },
                                                    modifier = Modifier.size(18.dp),
                                                ) {
                                                    Icon(Icons.Rounded.Close, "删除", Modifier.size(14.dp))
                                                }
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (sessionState.hotKeys.isEmpty() && sessionState.searchHistory.isEmpty()) {
                        item {
                            FeedPlaceholder(
                                title = "探索玩 Android 知识库",
                                message = "输入 Compose、Kotlin、面试等关键词，多个词可用空格隔开。",
                                loading = false,
                                onRetry = null,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 280.dp),
                            )
                        }
                    }
                }
            } else {
                val refresh = results.loadState.refresh
                val append = results.loadState.append
                val empty = results.itemCount == 0
                val refreshError = (refresh as? LoadState.Error)?.error?.feedErrorMessage()
                val appendError = (append as? LoadState.Error)?.error?.feedErrorMessage()

                LazyColumn(
                    state = resultsListState,
                    modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    when {
                        empty && refresh is LoadState.Loading -> item(key = "loading") {
                            FeedLoadingIndicator()
                        }
                        empty -> item(key = "empty") {
                            FeedPlaceholder(
                                title = if (refreshError != null) "搜索失败" else "没有找到相关文章",
                                message = refreshError ?: "换个关键词试试，或用空格组合多个关键词。",
                                loading = false,
                                onRetry = refreshError?.let { { results.retry() } },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 320.dp),
                            )
                        }
                        else -> {
                            item(key = "heading") {
                                FeedSectionHeading("“$activeQuery” 的结果", "已载入 ${results.itemCount} 篇")
                            }
                            if (refreshError != null) {
                                item(key = "refresh-error") {
                                    FeedError(refreshError) { results.retry() }
                                }
                            }
                            items(count = results.itemCount, key = results.itemKey { it.feedKey }) { index ->
                                results[index]?.let { item ->
                                    val targetId = item.collectArticleId
                                    val isCollected = (targetId != null && targetId in sessionState.collectedIds) ||
                                        (item.collect == true && sessionState.isLoggedIn)
                                    ArticleCard(
                                        article = item,
                                        isProject = false,
                                        isCollected = isCollected,
                                        highlightQuery = activeQuery,
                                        onTopicClick = onTopicClick,
                                        onToggleCollect = { clicked ->
                                            clicked.collectArticleId?.let { id ->
                                                viewModel.toggleCollect(id, onOpenAuth)
                                            }
                                        },
                                    )
                                }
                            }
                            item(key = "pagination") {
                                when {
                                    appendError != null -> FeedError("加载更多失败：$appendError") { results.retry() }
                                    append is LoadState.Loading -> Row(
                                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                                        Text("正在加载更多", style = MaterialTheme.typography.bodySmall)
                                    }
                                    append.endOfPaginationReached -> Text(
                                        "已显示全部搜索结果",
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
                FeedVerticalScrollbar(listState = resultsListState)
            }
            if (activeQuery.isBlank()) {
                FeedVerticalScrollbar(listState = idleListState)
            }
        }
    }
}
