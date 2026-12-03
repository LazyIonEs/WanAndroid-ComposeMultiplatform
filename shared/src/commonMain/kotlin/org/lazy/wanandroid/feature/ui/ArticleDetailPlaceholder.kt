package org.lazy.wanandroid.feature.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.lazy.wanandroid.LocalIsDesktopLayout
import org.lazy.wanandroid.getPlatform

@Composable
fun ArticleDetailPlaceholder() {
    val isDesktop = LocalIsDesktopLayout.current
    val modKey = if (getPlatform().name.startsWith("macOS", ignoreCase = true)) "⌘" else "Ctrl+"

    val content: @Composable (Modifier) -> Unit = { containerModifier ->
        Box(
            modifier = containerModifier.padding(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 420.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Box(
                        modifier = Modifier.padding(18.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoStories,
                            contentDescription = null,
                            modifier = Modifier.size(36.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }

                Text(
                    text = "选择一篇文章开始阅读",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "在左侧列表中点击任意文章、开源项目或横幅，即可在这里直接浏览正文并同步收藏。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                if (isDesktop) {
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Column {
                            ShortcutHintRow(label = "全局搜索文章与热词", shortcut = "${modKey}K")
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                            ShortcutHintRow(label = "快速切换主频道", shortcut = "${modKey}1–6")
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                            ShortcutHintRow(label = "展开 / 收起侧边栏", shortcut = "${modKey}\\")
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                            ShortcutHintRow(label = "刷新当前文章列表", shortcut = "${modKey}R / F5")
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                            ShortcutHintRow(label = "打开外观与设置", shortcut = "${modKey},")
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                            ShortcutHintRow(label = "关闭当前阅读页", shortcut = "Esc")
                        }
                    }
                }
            }
        }
    }

    if (isDesktop) {
        Row(Modifier.fillMaxSize()) {
            VerticalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
            )
            content(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.32f))
            )
        }
    } else {
        content(Modifier.fillMaxSize())
    }
}

@Composable
private fun ShortcutHintRow(label: String, shortcut: String) {
    ListItem(
        headlineContent = {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
        },
        trailingContent = {
            Badge(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Text(
                    text = shortcut,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}
