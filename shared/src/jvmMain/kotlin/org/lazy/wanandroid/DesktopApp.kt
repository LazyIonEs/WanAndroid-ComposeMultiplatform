package org.lazy.wanandroid

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuOpen
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.WindowAdaptiveInfo
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.NavDisplay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import org.koin.compose.navigation3.koinEntryProvider
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI
import org.lazy.wanandroid.core.data.model.DarkThemeConfig
import org.lazy.wanandroid.core.data.repository.SessionUiState
import org.lazy.wanandroid.feature.AppState
import org.lazy.wanandroid.feature.navigation.ArticleNavKey
import org.lazy.wanandroid.feature.navigation.AuthNavKey
import org.lazy.wanandroid.feature.navigation.CoinRankNavKey
import org.lazy.wanandroid.feature.navigation.CollectNavKey
import org.lazy.wanandroid.feature.navigation.HomeNavKey
import org.lazy.wanandroid.feature.navigation.PlazaNavKey
import org.lazy.wanandroid.feature.navigation.ProfileNavKey
import org.lazy.wanandroid.feature.navigation.ProjectNavKey
import org.lazy.wanandroid.feature.navigation.SearchNavKey
import org.lazy.wanandroid.feature.navigation.SettingsNavKey
import org.lazy.wanandroid.feature.rememberAppState
import org.lazy.wanandroid.navigation.LocalNavigator
import org.lazy.wanandroid.navigation.Navigator
import org.lazy.wanandroid.navigation.toCurrentSubStackEntries

private data class DesktopNavItem(
    val key: NavKey,
    val label: String,
    val shortcutKey: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val DESKTOP_DISCOVER_ITEMS = listOf(
    DesktopNavItem(HomeNavKey, "首页", "1", Icons.Rounded.Home, Icons.Outlined.Home),
    DesktopNavItem(PlazaNavKey, "广场", "2", Icons.Rounded.Explore, Icons.Outlined.Explore),
    DesktopNavItem(ProjectNavKey, "项目", "3", Icons.Rounded.Widgets, Icons.Outlined.Widgets),
)

private val DESKTOP_SPACE_ITEMS = listOf(
    DesktopNavItem(CollectNavKey, "收藏", "4", Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder),
    DesktopNavItem(CoinRankNavKey(0), "积分", "5", Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents),
    DesktopNavItem(ProfileNavKey, "我的", "6", Icons.Rounded.AccountCircle, Icons.Outlined.AccountCircle),
)

private val DESKTOP_SETTINGS_ITEM = DesktopNavItem(
    key = SettingsNavKey,
    label = "外观与设置",
    shortcutKey = ",",
    selectedIcon = Icons.Rounded.Settings,
    unselectedIcon = Icons.Outlined.Settings,
)

private val DESKTOP_TOP_LEVEL_KEYS: Set<NavKey> =
    (DESKTOP_DISCOVER_ITEMS + DESKTOP_SPACE_ITEMS + DESKTOP_SETTINGS_ITEM)
        .map { it.key }
        .toSet() + SearchNavKey

@Immutable
data class DesktopWindowChrome(
    val headerHeight: Dp = 48.dp,
    val controlsStartInset: Dp = 0.dp,
    val controlsEndInset: Dp = 0.dp,
    val sidebarGlassModifier: Modifier = Modifier,
    val useTranslucentSidebar: Boolean = false,
    val isFullscreen: Boolean = false,
    val popupHost: @Composable (@Composable () -> Unit) -> Unit = { it() },
)

@Stable
class DesktopShellState(
    val appState: AppState,
    val navigator: Navigator,
    val viewModel: AppViewModel,
    val isMacOS: Boolean,
) {
    var sidebarExpanded by mutableStateOf(true)
    var readerFocused by mutableStateOf(false)

    private val _refreshEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val refreshEvents: SharedFlow<Unit> = _refreshEvents.asSharedFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    @Composable
    fun darkThemeConfig(): DarkThemeConfig = viewModel.darkThemeConfig.collectAsState().value

    @Composable
    fun sessionState(): SessionUiState = viewModel.sessionState.collectAsState().value

    fun toggleSidebar() {
        sidebarExpanded = !sidebarExpanded
    }

    fun toggleReaderFocused() {
        readerFocused = !readerFocused
    }

    fun triggerRefresh() {
        _refreshEvents.tryEmit(Unit)
    }

    fun showMessage(message: String) {
        _messages.tryEmit(message)
    }

    fun setTheme(config: DarkThemeConfig) {
        viewModel.saveAppThemeConfig(config)
    }

    val isReaderActive: Boolean
        get() = appState.navigationState.currentKey is ArticleNavKey

    fun openHome() = navigator.navigate(HomeNavKey)
    fun openPlaza() = navigator.navigate(PlazaNavKey)
    fun openProjects() = navigator.navigate(ProjectNavKey)
    fun openCollect() = navigator.navigate(CollectNavKey)
    fun openCoinRank() = navigator.navigate(CoinRankNavKey(0))
    fun openProfile() = navigator.navigate(ProfileNavKey)
    fun openSearch() = navigator.navigate(SearchNavKey)
    fun openSettings() = navigator.navigate(SettingsNavKey)

    fun cycleTheme(current: DarkThemeConfig) {
        val next = when (current) {
            DarkThemeConfig.FOLLOW_SYSTEM -> DarkThemeConfig.LIGHT
            DarkThemeConfig.LIGHT -> DarkThemeConfig.DARK
            DarkThemeConfig.DARK -> DarkThemeConfig.FOLLOW_SYSTEM
        }
        viewModel.saveAppThemeConfig(next)
    }
}

@Composable
fun rememberDesktopShellState(
    viewModel: AppViewModel = koinViewModel(),
): DesktopShellState {
    val appState = rememberAppState(topLevelKeys = DESKTOP_TOP_LEVEL_KEYS)
    val navigator = remember(appState) { Navigator(appState.navigationState) }
    val isMacOS = remember {
        System.getProperty("os.name").orEmpty().lowercase().contains("mac")
    }
    return remember(appState, navigator, viewModel, isMacOS) {
        DesktopShellState(
            appState = appState,
            navigator = navigator,
            viewModel = viewModel,
            isMacOS = isMacOS,
        )
    }
}

@OptIn(KoinExperimentalAPI::class, ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun DesktopApp(
    shellState: DesktopShellState,
    chrome: DesktopWindowChrome = DesktopWindowChrome(),
    windowAdaptiveInfo: WindowAdaptiveInfo = currentWindowAdaptiveInfoV2(),
) {
    val darkThemeConfig by shellState.viewModel.darkThemeConfig.collectAsState()
    val sessionState by shellState.viewModel.sessionState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val appState = shellState.appState
    val navigator = shellState.navigator
    val currentKey = appState.navigationState.currentKey
    val currentTopKey = appState.navigationState.currentTopLevelKey
    var lastAutoCollapsed by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(shellState.viewModel) {
        shellState.viewModel.sessionEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(shellState) {
        shellState.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(currentKey) {
        if (currentKey !is ArticleNavKey && shellState.readerFocused) {
            shellState.readerFocused = false
        }
    }

    val selectedArticleKey = (currentKey as? ArticleNavKey)?.article?.feedKey

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                val hasPrimaryMod = event.isMetaPressed || event.isCtrlPressed
                when {
                    hasPrimaryMod && event.key == Key.K -> {
                        navigator.navigate(SearchNavKey)
                        true
                    }
                    hasPrimaryMod && event.key == Key.One -> {
                        navigator.navigate(HomeNavKey)
                        true
                    }
                    hasPrimaryMod && event.key == Key.Two -> {
                        navigator.navigate(PlazaNavKey)
                        true
                    }
                    hasPrimaryMod && event.key == Key.Three -> {
                        navigator.navigate(ProjectNavKey)
                        true
                    }
                    hasPrimaryMod && event.key == Key.Four -> {
                        navigator.navigate(CollectNavKey)
                        true
                    }
                    hasPrimaryMod && event.key == Key.Five -> {
                        navigator.navigate(CoinRankNavKey(0))
                        true
                    }
                    hasPrimaryMod && event.key == Key.Six -> {
                        navigator.navigate(ProfileNavKey)
                        true
                    }
                    hasPrimaryMod && event.key == Key.Comma -> {
                        navigator.navigate(SettingsNavKey)
                        true
                    }
                    hasPrimaryMod && (event.key == Key.Backslash || event.key == Key.B) -> {
                        shellState.toggleSidebar()
                        true
                    }
                    (hasPrimaryMod && event.key == Key.R) || event.key == Key.F5 -> {
                        shellState.triggerRefresh()
                        true
                    }
                    hasPrimaryMod && event.isShiftPressed && event.key == Key.F && currentKey is ArticleNavKey -> {
                        shellState.toggleReaderFocused()
                        true
                    }
                    event.key == Key.Escape -> {
                        when {
                            currentKey is ArticleNavKey && shellState.readerFocused -> {
                                shellState.readerFocused = false
                                true
                            }
                            appState.navigationState.currentSubStack.size > 1 -> {
                                navigator.goBack()
                                true
                            }
                            else -> false
                        }
                    }
                    else -> false
                }
            },
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(innerPadding)) {
            val windowWidth = maxWidth
            LaunchedEffect(windowWidth) {
                val shouldCollapse = windowWidth < 1020.dp
                val shouldExpand = windowWidth >= 1160.dp
                if (shouldCollapse && lastAutoCollapsed != true) {
                    lastAutoCollapsed = true
                    shellState.sidebarExpanded = false
                } else if (shouldExpand && lastAutoCollapsed == true) {
                    lastAutoCollapsed = false
                    shellState.sidebarExpanded = true
                }
            }

            Row(Modifier.fillMaxSize()) {
                DesktopSidebar(
                    shellState = shellState,
                    sessionState = sessionState,
                    currentTopKey = currentTopKey,
                    chrome = chrome,
                )

                VerticalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                )

                Surface(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                ) {
                    Column(Modifier.fillMaxSize()) {
                        DesktopWorkspaceHeader(
                            shellState = shellState,
                            darkThemeConfig = darkThemeConfig,
                            chrome = chrome,
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                        )

                        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                            val contentWidth = maxWidth
                            val baseDirective = calculatePaneScaffoldDirective(windowAdaptiveInfo)
                            val directive = remember(contentWidth, baseDirective, shellState.readerFocused) {
                                baseDirective.copy(
                                    maxHorizontalPartitions = if (contentWidth >= 840.dp && !shellState.readerFocused) 2 else 1,
                                    horizontalPartitionSpacerSize = 0.dp,
                                    maxVerticalPartitions = 1,
                                    verticalPartitionSpacerSize = 0.dp,
                                    defaultPanePreferredWidth = when {
                                        contentWidth >= 1400.dp -> 480.dp
                                        contentWidth >= 1120.dp -> 440.dp
                                        else -> 400.dp
                                    },
                                )
                            }
                            val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>(directive = directive)

                            CompositionLocalProvider(
                                LocalIsDesktopLayout provides true,
                                LocalNavigator provides navigator,
                                LocalWindowAdaptiveInfo provides windowAdaptiveInfo,
                                LocalAppState provides appState,
                                LocalSelectedArticleKey provides selectedArticleKey,
                                LocalDesktopRefreshEvents provides shellState.refreshEvents,
                                LocalDesktopMessage provides shellState::showMessage,
                                LocalDesktopReaderFocused provides shellState.readerFocused,
                                LocalToggleDesktopReaderFocused provides shellState::toggleReaderFocused,
                            ) {
                                NavDisplay(
                                    entries = appState.navigationState.toCurrentSubStackEntries(koinEntryProvider()),
                                    modifier = Modifier.fillMaxSize(),
                                    sceneStrategies = listOf(listDetailStrategy),
                                    onBack = {
                                        if (appState.navigationState.currentSubStack.size > 1) {
                                            navigator.goBack()
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DesktopSidebar(
    shellState: DesktopShellState,
    sessionState: SessionUiState,
    currentTopKey: NavKey,
    chrome: DesktopWindowChrome,
) {
    val expanded = shellState.sidebarExpanded
    val collapsedWidth = maxOf(84.dp, chrome.controlsStartInset + 6.dp)
    val sidebarWidth by animateDpAsState(targetValue = if (expanded) 228.dp else collapsedWidth)
    val modPrefix = if (shellState.isMacOS) "⌘" else "Ctrl+"
    val sidebarBg = if (chrome.useTranslucentSidebar) {
        Color.Transparent
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }

    Column(
        modifier = Modifier
            .width(sidebarWidth)
            .fillMaxHeight()
            .then(chrome.sidebarGlassModifier)
            .background(sidebarBg),
    ) {
        DesktopSidebarTopBand(
            expanded = expanded,
            modPrefix = modPrefix,
            chrome = chrome,
            onToggleSidebar = shellState::toggleSidebar,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            if (expanded) {
                SidebarSectionLabel("探索发现")
            }
            DESKTOP_DISCOVER_ITEMS.forEach { item ->
                DesktopSidebarItem(
                    item = item,
                    selected = currentTopKey == item.key,
                    expanded = expanded,
                    shortcutHint = "$modPrefix${item.shortcutKey}",
                    popupHost = chrome.popupHost,
                    onClick = { shellState.navigator.navigate(item.key) },
                )
            }

            if (expanded) {
                Spacer(Modifier.height(10.dp))
                SidebarSectionLabel("我的空间")
            } else {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                )
            }

            DESKTOP_SPACE_ITEMS.forEach { item ->
                val badgeCount = if (item.key == CollectNavKey && sessionState.isLoggedIn) {
                    sessionState.collectedIds.size
                } else {
                    0
                }
                val showDot = item.key == ProfileNavKey && sessionState.isLoggedIn
                DesktopSidebarItem(
                    item = item,
                    selected = currentTopKey == item.key,
                    expanded = expanded,
                    shortcutHint = "$modPrefix${item.shortcutKey}",
                    badgeCount = badgeCount,
                    showDot = showDot,
                    popupHost = chrome.popupHost,
                    onClick = { shellState.navigator.navigate(item.key) },
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 12.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            DesktopAccountFooter(
                sessionState = sessionState,
                expanded = expanded,
                popupHost = chrome.popupHost,
                onClick = {
                    shellState.navigator.navigate(
                        if (sessionState.isLoggedIn) ProfileNavKey else AuthNavKey
                    )
                },
            )
            DesktopSidebarItem(
                item = DESKTOP_SETTINGS_ITEM,
                selected = currentTopKey == SettingsNavKey,
                expanded = expanded,
                shortcutHint = "$modPrefix,",
                popupHost = chrome.popupHost,
                onClick = { shellState.navigator.navigate(SettingsNavKey) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DesktopSidebarTopBand(
    expanded: Boolean,
    modPrefix: String,
    chrome: DesktopWindowChrome,
    onToggleSidebar: () -> Unit,
) {
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 32.dp) {
        when {
            chrome.controlsStartInset > 0.dp -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(chrome.headerHeight)
                        .padding(start = chrome.controlsStartInset, end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Spacer(Modifier.weight(1f))
                    if (expanded) {
                        SidebarCollapseButton(
                            modPrefix = modPrefix,
                            popupHost = chrome.popupHost,
                            onClick = onToggleSidebar,
                        )
                    }
                }
            }
            expanded -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(chrome.headerHeight)
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.padding(start = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Code,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Text(
                            text = "WanAndroid",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    SidebarCollapseButton(
                        modPrefix = modPrefix,
                        popupHost = chrome.popupHost,
                        onClick = onToggleSidebar,
                    )
                }
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(chrome.headerHeight),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Code,
                            contentDescription = "WanAndroid",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SidebarCollapseButton(
    modPrefix: String,
    popupHost: @Composable (@Composable () -> Unit) -> Unit,
    onClick: () -> Unit,
) {
    val toggleLabel = "收起侧边栏 (${modPrefix}\\)"
    popupHost {
        TooltipBox(
            positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
            tooltip = { PlainTooltip { Text(toggleLabel) } },
            state = rememberTooltipState(),
        ) {
            IconButton(
                onClick = onClick,
                modifier = Modifier
                    .size(30.dp)
                    .pointerHoverIcon(PointerIcon.Hand),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.MenuOpen,
                    contentDescription = toggleLabel,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SidebarSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        maxLines = 1,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DesktopSidebarItem(
    item: DesktopNavItem,
    selected: Boolean,
    expanded: Boolean,
    shortcutHint: String,
    badgeCount: Int = 0,
    showDot: Boolean = false,
    popupHost: @Composable (@Composable () -> Unit) -> Unit,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val colors = MaterialTheme.colorScheme
    val containerColor = when {
        selected -> colors.primaryContainer.copy(alpha = 0.85f)
        hovered -> colors.onSurface.copy(alpha = 0.06f)
        else -> Color.Transparent
    }
    val contentColor = when {
        selected -> colors.onPrimaryContainer
        hovered -> colors.onSurface
        else -> colors.onSurfaceVariant
    }
    val iconTint = if (selected) colors.primary else contentColor

    val rowContent: @Composable () -> Unit = {
        Surface(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(if (expanded) 38.dp else 42.dp)
                .hoverable(interactionSource)
                .pointerHoverIcon(PointerIcon.Hand),
            shape = RoundedCornerShape(10.dp),
            color = containerColor,
            contentColor = contentColor,
        ) {
            if (expanded) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                        tint = iconTint,
                    )
                    Text(
                        text = item.label,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (badgeCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selected) colors.primary else colors.surfaceContainerHighest,
                                )
                                .padding(horizontal = 6.dp, vertical = 1.dp),
                        ) {
                            Text(
                                text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                            )
                        }
                    } else if (showDot) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(colors.primary),
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    val iconVector = if (selected) item.selectedIcon else item.unselectedIcon
                    when {
                        badgeCount > 0 -> BadgedBox(
                            badge = {
                                Badge(containerColor = colors.primary) {
                                    Text(if (badgeCount > 99) "99+" else badgeCount.toString())
                                }
                            },
                        ) {
                            Icon(
                                imageVector = iconVector,
                                contentDescription = item.label,
                                modifier = Modifier.size(20.dp),
                                tint = iconTint,
                            )
                        }
                        showDot -> BadgedBox(
                            badge = {
                                Badge(containerColor = colors.primary)
                            },
                        ) {
                            Icon(
                                imageVector = iconVector,
                                contentDescription = item.label,
                                modifier = Modifier.size(20.dp),
                                tint = iconTint,
                            )
                        }
                        else -> Icon(
                            imageVector = iconVector,
                            contentDescription = item.label,
                            modifier = Modifier.size(20.dp),
                            tint = iconTint,
                        )
                    }
                }
            }
        }
    }

    if (expanded) {
        rowContent()
    } else {
        popupHost {
            TooltipBox(
                positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                tooltip = { PlainTooltip { Text("${item.label} ($shortcutHint)") } },
                state = rememberTooltipState(),
            ) {
                rowContent()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DesktopAccountFooter(
    sessionState: SessionUiState,
    expanded: Boolean,
    popupHost: @Composable (@Composable () -> Unit) -> Unit,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val colors = MaterialTheme.colorScheme
    val userName = sessionState.user?.let { user ->
        user.nickname.ifBlank { user.username }
    }.orEmpty()
    val displayTitle = if (sessionState.isLoggedIn) userName.ifBlank { "已登录" } else "登录账号"
    val subtitle = if (sessionState.isLoggedIn) {
        sessionState.coinInfo?.let { "Lv.${it.level} · ${it.coinCount} 积分" }
            ?: "已同步云端会话"
    } else {
        "同步收藏与积分"
    }

    val tileContent: @Composable () -> Unit = {
        Surface(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .hoverable(interactionSource)
                .pointerHoverIcon(PointerIcon.Hand),
            shape = RoundedCornerShape(10.dp),
            color = when {
                hovered -> colors.onSurface.copy(alpha = 0.06f)
                sessionState.isLoggedIn -> colors.primaryContainer.copy(alpha = 0.42f)
                else -> colors.surfaceContainerHighest.copy(alpha = 0.45f)
            },
        ) {
            if (expanded) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(
                                if (sessionState.isLoggedIn) colors.primaryContainer else colors.surfaceContainerHighest,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (sessionState.isLoggedIn) {
                                Icons.Rounded.AccountCircle
                            } else {
                                Icons.Outlined.AccountCircle
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = if (sessionState.isLoggedIn) colors.primary else colors.onSurfaceVariant,
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        Text(
                            text = displayTitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (sessionState.isLoggedIn) {
                            Icons.Rounded.AccountCircle
                        } else {
                            Icons.Outlined.AccountCircle
                        },
                        contentDescription = displayTitle,
                        modifier = Modifier.size(20.dp),
                        tint = if (sessionState.isLoggedIn) colors.primary else colors.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (expanded) {
        tileContent()
    } else {
        popupHost {
            TooltipBox(
                positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                tooltip = { PlainTooltip { Text(displayTitle) } },
                state = rememberTooltipState(),
            ) {
                tileContent()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DesktopWorkspaceHeader(
    shellState: DesktopShellState,
    darkThemeConfig: DarkThemeConfig,
    chrome: DesktopWindowChrome,
) {
    val currentTopKey = shellState.appState.navigationState.currentTopLevelKey
    val currentKey = shellState.appState.navigationState.currentKey
    val showContextBackBar = shellState.appState.navigationState.currentSubStack.size > 1 &&
        currentKey !is ArticleNavKey &&
        currentKey !is AuthNavKey

    val sectionTitle = when (currentKey) {
        AuthNavKey -> "账号登录"
        is CoinRankNavKey -> if (currentKey.initialTab == 1) "积分明细" else "积分排行"
        else -> when (currentTopKey) {
            HomeNavKey -> "首页"
            PlazaNavKey -> "社区广场"
            ProjectNavKey -> "开源项目"
            SearchNavKey -> "全文搜索"
            CollectNavKey -> "我的收藏"
            is CoinRankNavKey -> "积分排行"
            ProfileNavKey -> "个人中心"
            SettingsNavKey -> "外观与设置"
            else -> "首页"
        }
    }

    val canRefreshCurrent = currentTopKey == HomeNavKey ||
        currentTopKey == PlazaNavKey ||
        currentTopKey == ProjectNavKey ||
        currentTopKey == CollectNavKey ||
        currentTopKey == CoinRankNavKey(0) ||
        currentTopKey is CoinRankNavKey

    val modPrefix = if (shellState.isMacOS) "⌘" else "Ctrl+"
    val endPadding = maxOf(12.dp, chrome.controlsEndInset + 8.dp)

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 32.dp) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(chrome.headerHeight)
                .padding(start = 12.dp, end = endPadding),
        ) {
            Row(
                modifier = Modifier.align(Alignment.CenterStart),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AnimatedVisibility(
                    visible = !shellState.sidebarExpanded,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    val expandLabel = "展开侧边栏 (${modPrefix}\\)"
                    chrome.popupHost {
                        TooltipBox(
                            positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                            tooltip = { PlainTooltip { Text(expandLabel) } },
                            state = rememberTooltipState(),
                        ) {
                            IconButton(
                                onClick = shellState::toggleSidebar,
                                modifier = Modifier
                                    .size(30.dp)
                                    .pointerHoverIcon(PointerIcon.Hand),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Menu,
                                    contentDescription = expandLabel,
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                if (showContextBackBar) {
                    chrome.popupHost {
                        TooltipBox(
                            positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                            tooltip = { PlainTooltip { Text("返回上级 (Esc)") } },
                            state = rememberTooltipState(),
                        ) {
                            IconButton(
                                onClick = shellState.navigator::goBack,
                                modifier = Modifier
                                    .size(30.dp)
                                    .pointerHoverIcon(PointerIcon.Hand),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "返回上级",
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }

                Text(
                    text = sectionTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 2.dp),
                )
            }

            GlobalSearchPill(
                shortcutHint = "${modPrefix}K",
                modifier = Modifier.align(Alignment.Center),
                onClick = { shellState.navigator.navigate(SearchNavKey) },
            )

            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (canRefreshCurrent) {
                    val refreshLabel = "刷新当前内容 (${modPrefix}R)"
                    chrome.popupHost {
                        TooltipBox(
                            positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                            tooltip = { PlainTooltip { Text(refreshLabel) } },
                            state = rememberTooltipState(),
                        ) {
                            IconButton(
                                onClick = shellState::triggerRefresh,
                                modifier = Modifier
                                    .size(30.dp)
                                    .pointerHoverIcon(PointerIcon.Hand),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = refreshLabel,
                                    modifier = Modifier.size(17.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                val themeIcon = when (darkThemeConfig) {
                    DarkThemeConfig.FOLLOW_SYSTEM -> Icons.Rounded.BrightnessAuto
                    DarkThemeConfig.LIGHT -> Icons.Rounded.LightMode
                    DarkThemeConfig.DARK -> Icons.Rounded.DarkMode
                }
                val themeLabel = when (darkThemeConfig) {
                    DarkThemeConfig.FOLLOW_SYSTEM -> "主题：跟随系统（点击切换）"
                    DarkThemeConfig.LIGHT -> "主题：浅色模式（点击切换）"
                    DarkThemeConfig.DARK -> "主题：深色模式（点击切换）"
                }
                chrome.popupHost {
                    TooltipBox(
                        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                        tooltip = { PlainTooltip { Text(themeLabel) } },
                        state = rememberTooltipState(),
                    ) {
                        IconButton(
                            onClick = { shellState.cycleTheme(darkThemeConfig) },
                            modifier = Modifier
                                .size(30.dp)
                                .pointerHoverIcon(PointerIcon.Hand),
                        ) {
                            Icon(
                                imageVector = themeIcon,
                                contentDescription = themeLabel,
                                modifier = Modifier.size(17.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlobalSearchPill(
    shortcutHint: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val colors = MaterialTheme.colorScheme

    Surface(
        onClick = onClick,
        modifier = modifier
            .height(30.dp)
            .widthIn(min = 210.dp, max = 340.dp)
            .hoverable(interactionSource)
            .pointerHoverIcon(PointerIcon.Hand),
        shape = RoundedCornerShape(9.dp),
        color = if (hovered) {
            colors.surfaceContainerHigh.copy(alpha = 0.85f)
        } else {
            colors.surfaceContainerLow
        },
        contentColor = colors.onSurfaceVariant,
        border = BorderStroke(
            width = 1.dp,
            color = if (hovered) {
                colors.primary.copy(alpha = 0.5f)
            } else {
                colors.outlineVariant.copy(alpha = 0.65f)
            },
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = colors.onSurfaceVariant,
            )
            Text(
                text = "搜索文章、作者或热词",
                modifier = Modifier.weight(1f, fill = false),
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = shortcutHint,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant.copy(alpha = 0.85f),
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(colors.surfaceContainerHighest.copy(alpha = 0.78f))
                    .padding(horizontal = 5.dp, vertical = 1.dp),
            )
        }
    }
}
