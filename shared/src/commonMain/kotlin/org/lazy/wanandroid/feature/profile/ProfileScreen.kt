package org.lazy.wanandroid.feature.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.lazy.wanandroid.feature.ui.FeedSectionHeading
import org.lazy.wanandroid.feature.ui.FeedVerticalScrollbar
import org.lazy.wanandroid.theme.WanAccents

@Composable
fun ProfileScreen(
    onOpenAuth: () -> Unit,
    onOpenCollect: () -> Unit,
    onOpenCoinRank: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val session by viewModel.sessionState.collectAsStateWithLifecycle()
    var confirmLogout by remember { mutableStateOf(false) }

    LaunchedEffect(session.isLoggedIn) {
        if (session.isLoggedIn) {
            viewModel.refreshProfile()
        }
    }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("退出登录") },
            text = { Text("退出后将清除本地会话 Cookie，需要重新登录才能同步收藏和积分。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmLogout = false
                        viewModel.logout()
                    }
                ) {
                    Text("确认退出", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmLogout = false }) { Text("取消") }
            },
        )
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val listState = rememberLazyListState()
        LazyColumn(
            state = listState,
            modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "hero") {
                val user = session.user
                val coin = session.coinInfo
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    if (user == null) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Rounded.AccountCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(52.dp),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("登录玩 Android 账号", style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        "解锁收藏夹云端同步、个人积分与排行查看",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                    )
                                }
                            }
                            Button(
                                onClick = onOpenAuth,
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                            ) {
                                Text("立即登录 / 注册", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    } else {
                        val displayName = user.nickname.ifBlank { user.username }.ifBlank { "WanAndroid 开发者" }
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Rounded.AccountCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(56.dp),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(displayName, style = MaterialTheme.typography.titleLarge)
                                        if (coin != null) {
                                            Badge(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                            ) {
                                                Text("Lv.${coin.level}", modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                            }
                                        }
                                    }
                                    Text(
                                        text = "@${user.username} · ID ${user.id}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                                    )
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f))

                            Row(Modifier.fillMaxWidth()) {
                                ProfileStatCell(
                                    label = "总积分",
                                    value = (coin?.coinCount ?: user.coinCount).toString(),
                                    modifier = Modifier.weight(1f).clickable { onOpenCoinRank(1) },
                                )
                                ProfileStatCell(
                                    label = "全站排名",
                                    value = coin?.rank?.takeIf { it.isNotBlank() } ?: "--",
                                    modifier = Modifier.weight(1f).clickable { onOpenCoinRank(0) },
                                )
                                ProfileStatCell(
                                    label = "已收藏",
                                    value = session.collectedIds.size.toString(),
                                    modifier = Modifier.weight(1f).clickable { onOpenCollect() },
                                )
                            }
                        }
                    }
                }
            }

            item { FeedSectionHeading("我的功能") }

            item {
                OutlinedCard(shape = RoundedCornerShape(22.dp)) {
                    Column {
                        ListItem(
                            modifier = Modifier.clickable(onClick = onOpenCollect),
                            leadingContent = { Icon(Icons.Rounded.Favorite, null, tint = WanAccents.HeartRed) },
                            headlineContent = { Text("我的收藏") },
                            supportingContent = {
                                Text(if (session.isLoggedIn) "共 ${session.collectedIds.size} 篇收藏文章" else "登录后管理文章与站外链接收藏")
                            },
                            trailingContent = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        )
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                        ListItem(
                            modifier = Modifier.clickable { onOpenCoinRank(0) },
                            leadingContent = { Icon(Icons.Rounded.EmojiEvents, null, tint = WanAccents.Gold) },
                            headlineContent = { Text("积分排行榜") },
                            supportingContent = { Text("查看全站开发者积分榜") },
                            trailingContent = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        )
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                        ListItem(
                            modifier = Modifier.clickable { onOpenCoinRank(1) },
                            leadingContent = { Icon(Icons.Rounded.History, null, tint = MaterialTheme.colorScheme.primary) },
                            headlineContent = { Text("我的积分明细") },
                            supportingContent = { Text("签到、分享与互动积分记录") },
                            trailingContent = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        )
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                        ListItem(
                            modifier = Modifier.clickable(onClick = onOpenSettings),
                            leadingContent = { Icon(Icons.Rounded.Settings, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                            headlineContent = { Text("外观与设置") },
                            supportingContent = { Text("主题外观、阅读说明与开源信息") },
                            trailingContent = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        )
                    }
                }
            }

            if (session.isLoggedIn) {
                item {
                    OutlinedButton(
                        onClick = { confirmLogout = true },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("退出当前账号", fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
        FeedVerticalScrollbar(listState = listState)
    }
}

@Composable
private fun ProfileStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
        )
    }
}
