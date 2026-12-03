package org.lazy.wanandroid.feature.ui

import androidx.compose.foundation.ContextMenuArea
import androidx.compose.foundation.ContextMenuItem
import androidx.compose.runtime.Composable

@Composable
internal actual fun ArticleContextMenuContainer(
    isCollected: Boolean,
    canToggleCollect: Boolean,
    onOpenInBrowser: () -> Unit,
    onCopyLink: () -> Unit,
    onToggleCollect: () -> Unit,
    content: @Composable () -> Unit,
) {
    ContextMenuArea(
        items = {
            buildList {
                add(ContextMenuItem("在浏览器中打开", onClick = onOpenInBrowser))
                add(ContextMenuItem("复制文章链接", onClick = onCopyLink))
                if (canToggleCollect) {
                    add(
                        ContextMenuItem(
                            label = if (isCollected) "取消收藏" else "收藏文章",
                            onClick = onToggleCollect,
                        )
                    )
                }
            }
        },
        content = content,
    )
}
