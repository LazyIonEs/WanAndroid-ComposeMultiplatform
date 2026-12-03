package org.lazy.wanandroid.feature.ui

import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.defaultScrollbarStyle
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal actual fun BoxScope.FeedVerticalScrollbar(
    listState: LazyListState,
    modifier: Modifier,
) {
    VerticalScrollbar(
        adapter = rememberScrollbarAdapter(scrollState = listState),
        modifier = modifier
            .align(Alignment.CenterEnd)
            .fillMaxHeight()
            .padding(end = 3.dp, top = 6.dp, bottom = 6.dp),
        style = defaultScrollbarStyle().copy(
            thickness = 6.dp,
            minimalHeight = 32.dp,
            shape = RoundedCornerShape(3.dp),
            unhoverColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.22f),
            hoverColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
        ),
    )
}
