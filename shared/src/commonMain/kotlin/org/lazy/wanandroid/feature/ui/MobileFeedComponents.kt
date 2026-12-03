package org.lazy.wanandroid.feature.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import org.lazy.wanandroid.LocalDesktopMessage
import org.lazy.wanandroid.LocalIsDesktopLayout
import org.lazy.wanandroid.LocalSelectedArticleKey
import org.lazy.wanandroid.collectArticleId
import org.lazy.wanandroid.core.network.model.Article
import org.lazy.wanandroid.feedKey
import org.lazy.wanandroid.theme.WanAccents

@Composable
internal fun HomeQuickActionsRow(
    onOpenSearch: () -> Unit,
    onOpenCollect: () -> Unit,
    onOpenCoinRank: () -> Unit,
    onOpenProjects: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "search") {
            ElevatedAssistChip(
                onClick = onOpenSearch,
                label = { Text("热词搜索") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        modifier = Modifier.size(AssistChipDefaults.IconSize),
                    )
                },
            )
        }
        item(key = "collect") {
            ElevatedAssistChip(
                onClick = onOpenCollect,
                label = { Text("我的收藏") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(AssistChipDefaults.IconSize),
                        tint = WanAccents.HeartRed,
                    )
                },
            )
        }
        item(key = "coin") {
            ElevatedAssistChip(
                onClick = onOpenCoinRank,
                label = { Text("积分排行") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        modifier = Modifier.size(AssistChipDefaults.IconSize),
                        tint = WanAccents.Gold,
                    )
                },
            )
        }
        item(key = "projects") {
            ElevatedAssistChip(
                onClick = onOpenProjects,
                label = { Text("开源项目") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Widgets,
                        contentDescription = null,
                        modifier = Modifier.size(AssistChipDefaults.IconSize),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                },
            )
        }
    }
}

@Composable
internal fun FeedEditorialHeader(section: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = when (section) {
                "plaza" -> "社区动态"
                "projects" -> "开源灵感"
                else -> "每日精选"
            },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = when (section) {
                "plaza" -> "发现开发者的最新分享"
                "projects" -> "精选开源项目与实践"
                else -> "保持好奇，持续进步"
            },
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
internal fun FeedSectionHeading(title: String, detail: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        if (detail != null) {
            Badge(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Text(detail, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
            }
        }
    }
}

@Composable
internal fun ArticleCard(
    article: Article,
    isProject: Boolean,
    featured: Boolean = false,
    isCollected: Boolean = false,
    highlightQuery: String = "",
    onTopicClick: (Article) -> Unit,
    onToggleCollect: ((Article) -> Unit)? = null,
) {
    val isDesktop = LocalIsDesktopLayout.current
    val selectedArticleKey = LocalSelectedArticleKey.current
    val isSelected = isDesktop && selectedArticleKey == article.feedKey
    val uriHandler = LocalUriHandler.current
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    val desktopMessage = LocalDesktopMessage.current
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val colors = MaterialTheme.colorScheme
    val usePrimarySurface = featured || isSelected
    val foreground = if (usePrimarySurface) colors.onPrimaryContainer else colors.onSurface
    val secondary = if (usePrimarySurface) colors.onPrimaryContainer.copy(alpha = 0.78f) else colors.onSurfaceVariant
    val author = article.author?.takeIf { it.isNotBlank() } ?: article.shareUser?.takeIf { it.isNotBlank() } ?: "匿名分享"
    val date = article.niceDate?.takeIf { it.isNotBlank() } ?: article.niceShareDate.orEmpty()
    val hasCoverImage = isProject && !article.envelopePic.isNullOrBlank()
    val cardShape = RoundedCornerShape(if (isDesktop) 14.dp else 22.dp)
    val canToggleCollect = onToggleCollect != null && article.collectArticleId != null

    val cardContent: @Composable ColumnScope.() -> Unit = {
        Column(
            modifier = Modifier.padding(if (isDesktop) 14.dp else 18.dp),
            verticalArrangement = Arrangement.spacedBy(if (isDesktop) 8.dp else 10.dp),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (article.pinned) {
                    Badge(
                        containerColor = if (usePrimarySurface) colors.primary else colors.primaryContainer,
                        contentColor = if (usePrimarySurface) colors.onPrimary else colors.onPrimaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(Icons.Rounded.PushPin, null, Modifier.size(11.dp))
                            Text("站内置顶")
                        }
                    }
                }
                if (article.fresh == true) {
                    Badge(
                        containerColor = WanAccents.HotOrange.copy(alpha = 0.14f),
                        contentColor = WanAccents.HotOrange,
                    ) {
                        Text("新", modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                    }
                }
                val chapterLabel = listOfNotNull(
                    article.superChapterName?.takeIf { it.isNotBlank() },
                    article.chapterName?.takeIf { it.isNotBlank() && it != article.superChapterName },
                ).joinToString(" · ")
                if (chapterLabel.isNotBlank()) {
                    Badge(
                        containerColor = colors.surfaceContainerHighest,
                        contentColor = secondary,
                    ) {
                        Text(chapterLabel, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                    }
                }
                article.tags?.take(2)?.forEach { tag ->
                    tag.name?.takeIf { it.isNotBlank() }?.let { tagName ->
                        Badge(
                            containerColor = colors.secondaryContainer,
                            contentColor = colors.onSecondaryContainer,
                        ) {
                            Text(tagName, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val titleStyle = if (featured && !isDesktop) {
                        MaterialTheme.typography.titleLarge
                    } else {
                        MaterialTheme.typography.titleMedium
                    }
                    if (highlightQuery.isNotBlank()) {
                        Text(
                            text = buildHighlightedText(article.title, highlightQuery, colors.primary),
                            style = titleStyle,
                        )
                    } else {
                        Text(text = article.title, style = titleStyle)
                    }
                    article.desc?.takeIf { it.isNotBlank() }?.let { desc ->
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = secondary,
                            maxLines = if (isDesktop) 2 else 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (hasCoverImage) {
                    AsyncImage(
                        model = article.envelopePic,
                        contentDescription = article.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(width = if (isDesktop) 68.dp else 76.dp, height = if (isDesktop) 92.dp else 104.dp)
                            .clip(RoundedCornerShape(if (isDesktop) 10.dp else 14.dp)),
                    )
                } else if (isProject) {
                    Icon(
                        imageVector = Icons.Rounded.Code,
                        contentDescription = null,
                        modifier = Modifier.padding(top = 4.dp).size(28.dp),
                        tint = colors.primary,
                    )
                }
            }

            HorizontalDivider(color = foreground.copy(alpha = 0.08f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.AccountCircle,
                    contentDescription = null,
                    modifier = Modifier.size(if (isDesktop) 20.dp else 22.dp),
                    tint = secondary,
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = author,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (date.isNotBlank()) {
                        Text(
                            text = date,
                            style = MaterialTheme.typography.bodySmall,
                            color = secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (canToggleCollect) {
                    IconToggleButton(
                        checked = isCollected,
                        onCheckedChange = { onToggleCollect.invoke(article) },
                        modifier = if (isDesktop) Modifier.size(34.dp).pointerHoverIcon(PointerIcon.Hand) else Modifier,
                        colors = IconButtonDefaults.iconToggleButtonColors(
                            checkedContentColor = WanAccents.HeartRed,
                            contentColor = secondary,
                        ),
                    ) {
                        Icon(
                            imageVector = if (isCollected) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (isCollected) "取消收藏" else "收藏",
                            modifier = if (isDesktop) Modifier.size(18.dp) else Modifier,
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = secondary,
                    )
                }
            }
        }
    }

    val renderCard: @Composable () -> Unit = {
        if (isDesktop) {
            val containerColor = when {
                isSelected -> colors.primaryContainer.copy(alpha = 0.58f)
                featured -> colors.primaryContainer
                isHovered -> colors.surfaceContainerLow
                else -> colors.surface
            }
            val border = when {
                isSelected -> BorderStroke(1.5.dp, colors.primary)
                isHovered -> BorderStroke(1.dp, colors.primary.copy(alpha = 0.45f))
                featured -> null
                else -> BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.65f))
            }
            Card(
                onClick = { onTopicClick(article) },
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerHoverIcon(PointerIcon.Hand),
                shape = cardShape,
                colors = CardDefaults.cardColors(
                    containerColor = containerColor,
                    contentColor = foreground,
                ),
                border = border,
                interactionSource = interactionSource,
                content = cardContent,
            )
        } else if (featured) {
            Card(
                onClick = { onTopicClick(article) },
                modifier = Modifier.fillMaxWidth(),
                shape = cardShape,
                colors = CardDefaults.cardColors(
                    containerColor = colors.primaryContainer,
                    contentColor = foreground,
                ),
                content = cardContent,
            )
        } else {
            OutlinedCard(
                onClick = { onTopicClick(article) },
                modifier = Modifier.fillMaxWidth(),
                shape = cardShape,
                content = cardContent,
            )
        }
    }

    if (isDesktop) {
        ArticleContextMenuContainer(
            isCollected = isCollected,
            canToggleCollect = canToggleCollect,
            onOpenInBrowser = { uriHandler.openUri(article.link) },
            onCopyLink = {
                clipboardManager.setText(AnnotatedString(article.link))
                desktopMessage?.invoke("已复制文章链接")
            },
            onToggleCollect = { onToggleCollect?.invoke(article) },
            content = renderCard,
        )
    } else {
        renderCard()
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun FeedLoadingIndicator(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth().heightIn(min = 240.dp),
        contentAlignment = Alignment.Center,
    ) {
        ContainedLoadingIndicator()
    }
}

private fun buildHighlightedText(text: String, query: String, highlightColor: Color): AnnotatedString {
    val tokens = query.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    if (tokens.isEmpty()) return AnnotatedString(text)
    val lower = text.lowercase()
    val ranges = mutableListOf<IntRange>()
    for (token in tokens) {
        val t = token.lowercase()
        var index = lower.indexOf(t)
        while (index >= 0) {
            ranges += index until (index + t.length)
            index = lower.indexOf(t, index + t.length)
        }
    }
    if (ranges.isEmpty()) return AnnotatedString(text)
    val sorted = ranges.sortedBy { it.first }
    return buildAnnotatedString {
        var cursor = 0
        for (range in sorted) {
            if (range.first < cursor) continue
            if (range.first > cursor) append(text.substring(cursor, range.first))
            withStyle(SpanStyle(color = highlightColor, fontWeight = FontWeight.Bold)) {
                append(text.substring(range.first, range.last + 1))
            }
            cursor = range.last + 1
        }
        if (cursor < text.length) append(text.substring(cursor))
    }
}
