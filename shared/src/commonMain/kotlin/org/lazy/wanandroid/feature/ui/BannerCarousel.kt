package org.lazy.wanandroid.feature.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.HorizontalCenteredHeroCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.lazy.wanandroid.LocalIsDesktopLayout
import org.lazy.wanandroid.core.network.model.BannerItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BannerCarousel(
    banners: List<BannerItem>,
    onBannerClick: (BannerItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (banners.isEmpty()) return

    val isDesktop = LocalIsDesktopLayout.current
    val carouselState = rememberCarouselState { banners.size }
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(carouselState, banners.size, isHovered) {
        if (banners.size <= 1) return@LaunchedEffect
        while (true) {
            delay(4500L)
            if (!carouselState.isScrollInProgress && !isHovered) {
                val next = (carouselState.currentItem + 1) % banners.size
                carouselState.animateScrollToItem(next, animationSpec = tween(durationMillis = 500))
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(if (isDesktop) Modifier.hoverable(interactionSource) else Modifier),
    ) {
        HorizontalCenteredHeroCarousel(
            state = carouselState,
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isDesktop) 152.dp else 188.dp),
            itemSpacing = 8.dp,
            contentPadding = PaddingValues(0.dp),
        ) { index ->
            val banner = banners[index]
            val range = (carouselItemDrawInfo.maxSize - carouselItemDrawInfo.minSize).coerceAtLeast(1f)
            val overlayAlpha = ((carouselItemDrawInfo.size - carouselItemDrawInfo.minSize) / range)
                .coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .maskClip(RoundedCornerShape(if (isDesktop) 16.dp else 24.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .then(if (isDesktop) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier)
                    .clickable { onBannerClick(banner) },
            ) {
                AsyncImage(
                    model = banner.imagePath,
                    contentDescription = banner.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.15f),
                                    Color.Black.copy(alpha = 0.72f),
                                ),
                            )
                        )
                )
                Badge(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(if (isDesktop) 12.dp else 14.dp)
                        .graphicsLayer { alpha = overlayAlpha },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ) {
                    Text("精选推荐", modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                }
                if (banner.title.isNotBlank()) {
                    Text(
                        text = banner.title,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(
                                horizontal = if (isDesktop) 14.dp else 18.dp,
                                vertical = if (isDesktop) 12.dp else 14.dp,
                            )
                            .graphicsLayer { alpha = overlayAlpha },
                        style = if (isDesktop) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (isDesktop && banners.size > 1) {
            AnimatedVisibility(
                visible = isHovered,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 8.dp),
            ) {
                Surface(
                    onClick = {
                        scope.launch {
                            val prev = (carouselState.currentItem - 1 + banners.size) % banners.size
                            carouselState.animateScrollToItem(prev, animationSpec = tween(320))
                        }
                    },
                    modifier = Modifier.size(30.dp).pointerHoverIcon(PointerIcon.Hand),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shadowElevation = 2.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "上一张",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = isHovered,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp),
            ) {
                Surface(
                    onClick = {
                        scope.launch {
                            val next = (carouselState.currentItem + 1) % banners.size
                            carouselState.animateScrollToItem(next, animationSpec = tween(320))
                        }
                    },
                    modifier = Modifier.size(30.dp).pointerHoverIcon(PointerIcon.Hand),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shadowElevation = 2.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "下一张",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}
