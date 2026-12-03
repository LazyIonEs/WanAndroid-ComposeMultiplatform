package org.lazy.wanandroid.feature.ui

import androidx.compose.runtime.Composable

@Composable
internal expect fun ArticleContextMenuContainer(
    isCollected: Boolean,
    canToggleCollect: Boolean,
    onOpenInBrowser: () -> Unit,
    onCopyLink: () -> Unit,
    onToggleCollect: () -> Unit,
    content: @Composable () -> Unit,
)
