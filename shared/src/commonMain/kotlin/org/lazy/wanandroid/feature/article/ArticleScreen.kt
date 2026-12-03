package org.lazy.wanandroid.feature.article

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.nucleusframework.webview.web.WebView
import dev.nucleusframework.webview.web.rememberWebViewNavigator
import dev.nucleusframework.webview.web.rememberWebViewState
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.lazy.wanandroid.LocalDesktopMessage
import org.lazy.wanandroid.LocalDesktopReaderFocused
import org.lazy.wanandroid.LocalIsDesktopLayout
import org.lazy.wanandroid.LocalToggleDesktopReaderFocused
import org.lazy.wanandroid.collectArticleId
import org.lazy.wanandroid.core.data.repository.SessionRepository
import org.lazy.wanandroid.core.network.model.Article
import org.lazy.wanandroid.getPlatform
import org.lazy.wanandroid.theme.WanAccents
import org.lazy.wanandroid.utils.WanAndroidRequestInterceptor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleScreen(
    article: Article,
    onBack: () -> Unit = {},
    onOpenAuth: () -> Unit = {},
    sessionRepository: SessionRepository = koinInject(),
) {
    val isDesktop = LocalIsDesktopLayout.current
    val readerFocused = LocalDesktopReaderFocused.current
    val toggleReaderFocused = LocalToggleDesktopReaderFocused.current
    val desktopMessage = LocalDesktopMessage.current
    val state = rememberWebViewState(article.link)
    val navigator = rememberWebViewNavigator(requestInterceptor = WanAndroidRequestInterceptor)
    val uriHandler = LocalUriHandler.current
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val session by sessionRepository.state.collectAsStateWithLifecycle()

    val collectId = article.collectArticleId
    val isCollected = (collectId != null && collectId in session.collectedIds) ||
        (article.collect == true && session.isLoggedIn)

    val hostLabel = remember(article.link) {
        article.link.removePrefix("https://").removePrefix("http://").substringBefore("/")
    }
    val modKey = remember {
        if (getPlatform().name.startsWith("macOS", ignoreCase = true)) "⌘" else "Ctrl+"
    }

    if (isDesktop) {
        Row(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            if (!readerFocused) {
                VerticalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                )
            }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 32.dp) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                ReaderToolbarIcon(
                                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                    tooltip = "网页后退",
                                    enabled = navigator.canGoBack,
                                    onClick = { navigator.navigateBack() },
                                )
                                ReaderToolbarIcon(
                                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                                    tooltip = "网页前进",
                                    enabled = navigator.canGoForward,
                                    onClick = { navigator.navigateForward() },
                                )
                                ReaderToolbarIcon(
                                    icon = Icons.Rounded.Refresh,
                                    tooltip = "刷新网页",
                                    onClick = { navigator.reload() },
                                )
                            }

                            Surface(
                                modifier = Modifier.weight(1f).height(32.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Public,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = article.title,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    if (hostLabel.isNotBlank()) {
                                        Text(
                                            text = hostLabel,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                if (collectId != null) {
                                    TooltipBox(
                                        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                                        tooltip = {
                                            PlainTooltip { Text(if (isCollected) "取消收藏" else "收藏文章") }
                                        },
                                        state = rememberTooltipState(),
                                    ) {
                                        IconToggleButton(
                                            checked = isCollected,
                                            onCheckedChange = {
                                                scope.launch {
                                                    if (!sessionRepository.toggleCollect(collectId)) {
                                                        onOpenAuth()
                                                    }
                                                }
                                            },
                                            modifier = Modifier.size(32.dp).pointerHoverIcon(PointerIcon.Hand),
                                            colors = IconButtonDefaults.iconToggleButtonColors(
                                                checkedContentColor = WanAccents.HeartRed,
                                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            ),
                                        ) {
                                            Icon(
                                                imageVector = if (isCollected) {
                                                    Icons.Rounded.Favorite
                                                } else {
                                                    Icons.Rounded.FavoriteBorder
                                                },
                                                contentDescription = if (isCollected) "取消收藏" else "收藏文章",
                                                modifier = Modifier.size(17.dp),
                                            )
                                        }
                                    }
                                }
                                ReaderToolbarIcon(
                                    icon = Icons.Rounded.ContentCopy,
                                    tooltip = "复制文章链接",
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(article.link))
                                        desktopMessage?.invoke("已复制文章链接")
                                    },
                                )
                                ReaderToolbarIcon(
                                    icon = Icons.AutoMirrored.Rounded.OpenInNew,
                                    tooltip = "在浏览器中打开",
                                    onClick = { uriHandler.openUri(article.link) },
                                )
                                if (toggleReaderFocused != null) {
                                    ReaderToolbarIcon(
                                        icon = if (readerFocused) {
                                            Icons.Rounded.CloseFullscreen
                                        } else {
                                            Icons.Rounded.OpenInFull
                                        },
                                        tooltip = if (readerFocused) {
                                            "退出专注阅读 (${modKey}⇧F)"
                                        } else {
                                            "专注阅读 (${modKey}⇧F)"
                                        },
                                        onClick = toggleReaderFocused,
                                    )
                                }
                                ReaderToolbarIcon(
                                    icon = Icons.Rounded.Close,
                                    tooltip = "关闭阅读页 (Esc)",
                                    onClick = onBack,
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = state.isLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(2.dp))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    WebView(
                        state = state,
                        modifier = Modifier.fillMaxSize(),
                        navigator = navigator,
                    )
                }
            }
        }
        return
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = article.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (hostLabel.isNotBlank()) {
                        Text(
                            text = hostLabel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "返回",
                    )
                }
            },
            actions = {
                if (collectId != null) {
                    IconToggleButton(
                        checked = isCollected,
                        onCheckedChange = {
                            scope.launch {
                                if (!sessionRepository.toggleCollect(collectId)) {
                                    onOpenAuth()
                                }
                            }
                        },
                        colors = IconButtonDefaults.iconToggleButtonColors(
                            checkedContentColor = WanAccents.HeartRed,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    ) {
                        Icon(
                            imageVector = if (isCollected) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (isCollected) "取消收藏" else "收藏文章",
                        )
                    }
                }
                IconButton(onClick = { navigator.reload() }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "刷新网页")
                }
                IconButton(onClick = { uriHandler.openUri(article.link) }) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "浏览器打开")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            windowInsets = WindowInsets(0),
        )

        AnimatedVisibility(visible = state.isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            WebView(
                state = state,
                modifier = Modifier.fillMaxSize(),
                navigator = navigator,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderToolbarIcon(
    icon: ImageVector,
    tooltip: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = { PlainTooltip { Text(tooltip) } },
        state = rememberTooltipState(),
    ) {
        IconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .size(32.dp)
                .then(if (enabled) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = tooltip,
                modifier = Modifier.size(17.dp),
            )
        }
    }
}
