package org.lazy.wanandroid

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.rememberWindowState
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import dev.nucleusframework.application.DecoratedWindow
import dev.nucleusframework.application.nucleusApplication
import dev.nucleusframework.core.runtime.Platform
import dev.nucleusframework.darkmodedetector.isSystemInDarkMode
import dev.nucleusframework.window.LocalWindowChromeInsets
import dev.nucleusframework.window.NucleusDecoratedWindowTheme
import dev.nucleusframework.window.TitleBarPlacement
import dev.nucleusframework.window.WindowAppearance
import dev.nucleusframework.window.WindowAppearanceMode
import dev.nucleusframework.window.WindowBackground
import dev.nucleusframework.window.WindowControls
import dev.nucleusframework.window.WindowGlassRegionKind
import dev.nucleusframework.window.WindowScaffold
import dev.nucleusframework.window.WindowsBackdrop
import dev.nucleusframework.window.WindowsBackdropStyle
import dev.nucleusframework.window.macOSLargeCornerRadius
import dev.nucleusframework.window.tao.NativePopupLayers
import dev.nucleusframework.window.utils.linux.rememberLinuxButtonLayout
import dev.nucleusframework.window.windowDragArea
import dev.nucleusframework.window.windowGlassRegion
import org.koin.core.context.GlobalContext
import org.koin.core.context.stopKoin
import org.lazy.wanandroid.core.data.model.DarkThemeConfig
import org.lazy.wanandroid.di.initKoin
import org.lazy.wanandroid.theme.AppTheme

private val DESKTOP_HEADER_HEIGHT = 48.dp

fun main(args: Array<String>) = nucleusApplication(args) {
    // Bootstrap native-image and the single-instance check before creating shared services.
    remember { initKoin(); GlobalContext.get() }
    val viewModelOwner = remember {
        object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            viewModelOwner.viewModelStore.clear()
            stopKoin()
        }
    }

    CompositionLocalProvider(LocalViewModelStoreOwner provides viewModelOwner) {
        val shellState = rememberDesktopShellState()
        val appearance = shellState.darkThemeConfig()
        val systemDark = isSystemInDarkMode()
        val dark = when (appearance) {
            DarkThemeConfig.FOLLOW_SYSTEM -> systemDark
            DarkThemeConfig.LIGHT -> false
            DarkThemeConfig.DARK -> true
        }
        val appearanceMode = when (appearance) {
            DarkThemeConfig.FOLLOW_SYSTEM -> WindowAppearanceMode.System
            DarkThemeConfig.LIGHT -> WindowAppearanceMode.Light
            DarkThemeConfig.DARK -> WindowAppearanceMode.Dark
        }

        // One shared Compose Multiplatform / Material 3 Expressive interface on every desktop OS.
        NucleusDecoratedWindowTheme(isDark = dark) {
            DecoratedWindow(
                onCloseRequest = ::exitApplication,
                state = rememberWindowState(width = 1320.dp, height = 860.dp),
                title = "WanAndroid",
                nativeContextMenu = true,
                minimumSize = DpSize(860.dp, 620.dp),
            ) {
                val uriHandler = LocalUriHandler.current
                val linuxLayout = if (Platform.Current == Platform.Linux) {
                    rememberLinuxButtonLayout()
                } else {
                    null
                }

                AppTheme(darkThemeConfig = appearance, systemDarkTheme = systemDark) {
                    WindowBackground(MaterialTheme.colorScheme.surfaceContainerLow)
                    WindowAppearance(appearanceMode)
                    WindowsBackdrop(WindowsBackdropStyle.Mica)

                    DesktopNativeMenuBar(
                        shellState = shellState,
                        darkThemeConfig = appearance,
                        onQuit = ::exitApplication,
                        onMinimize = { nucleusWindow.setMinimized(true) },
                        onToggleMaximize = { nucleusWindow.setMaximized(!nucleusWindow.isMaximized) },
                        onToggleFullscreen = { nucleusWindow.setFullscreen(!nucleusWindow.isFullscreen) },
                        onOpenWebsite = { uriHandler.openUri("https://wanandroid.com") },
                    )

                    WindowScaffold(
                        modifier = Modifier.macOSLargeCornerRadius(),
                        titleBarPlacement = TitleBarPlacement.Overlay(
                            autoHideInFullscreen = Platform.Current == Platform.MacOS,
                            passThroughToContent = true,
                        ),
                        titleBar = {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(DESKTOP_HEADER_HEIGHT)
                                    .windowDragArea(),
                            ) {
                                when (Platform.Current) {
                                    Platform.Windows -> {
                                        WindowControls(Modifier.align(Alignment.CenterEnd))
                                    }
                                    Platform.Linux -> {
                                        val controlsAlign = if (linuxLayout?.controlsOnRight != false) {
                                            Alignment.CenterEnd
                                        } else {
                                            Alignment.CenterStart
                                        }
                                        WindowControls(Modifier.align(controlsAlign))
                                    }
                                    else -> Unit
                                }
                            }
                        },
                    ) {
                        val chromeInsets = LocalWindowChromeInsets.current
                        val layoutDirection = LocalLayoutDirection.current
                        val controlsStartInset = when (Platform.Current) {
                            Platform.MacOS -> chromeInsets.controlsInsets.calculateLeftPadding(layoutDirection)
                            Platform.Linux -> if (linuxLayout?.controlsOnRight == false) {
                                (linuxLayout.buttons.size * 36 + 14).dp
                            } else {
                                0.dp
                            }
                            else -> 0.dp
                        }
                        val controlsEndInset = when (Platform.Current) {
                            Platform.Windows -> if (this@DecoratedWindow.state.isFullscreen) 48.dp else 144.dp
                            Platform.Linux -> if (linuxLayout?.controlsOnRight != false) {
                                ((linuxLayout?.buttons?.size ?: 3) * 36 + 14).dp
                            } else {
                                0.dp
                            }
                            else -> 0.dp
                        }
                        val sidebarGlassModifier = if (Platform.Current == Platform.MacOS) {
                            Modifier.windowGlassRegion(WindowGlassRegionKind.Sidebar)
                        } else {
                            Modifier
                        }
                        val useTranslucentSidebar =
                            Platform.Current == Platform.MacOS || Platform.Current == Platform.Windows

                        val chrome = remember(
                            controlsStartInset,
                            controlsEndInset,
                            sidebarGlassModifier,
                            useTranslucentSidebar,
                            this@DecoratedWindow.state.isFullscreen,
                        ) {
                            DesktopWindowChrome(
                                headerHeight = DESKTOP_HEADER_HEIGHT,
                                controlsStartInset = controlsStartInset,
                                controlsEndInset = controlsEndInset,
                                sidebarGlassModifier = sidebarGlassModifier,
                                useTranslucentSidebar = useTranslucentSidebar,
                                isFullscreen = this@DecoratedWindow.state.isFullscreen,
                                popupHost = { content -> NativePopupLayers(content) },
                            )
                        }

                        DesktopApp(
                            shellState = shellState,
                            chrome = chrome,
                        )
                    }
                }
            }
        }
    }
}
