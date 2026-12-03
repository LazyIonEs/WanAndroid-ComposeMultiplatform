package org.lazy.wanandroid.feature.ui

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
internal expect fun BoxScope.FeedVerticalScrollbar(
    listState: LazyListState,
    modifier: Modifier = Modifier,
)
