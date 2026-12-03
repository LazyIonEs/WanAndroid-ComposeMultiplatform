package org.lazy.wanandroid

import androidx.compose.runtime.Composable
import dev.nucleusframework.menu.macos.NativeKeyShortcut
import dev.nucleusframework.menu.macos.NativeMenuBar
import dev.nucleusframework.menu.macos.NsMenuItemImage
import org.lazy.wanandroid.core.data.model.DarkThemeConfig

@Composable
fun DesktopNativeMenuBar(
    shellState: DesktopShellState,
    darkThemeConfig: DarkThemeConfig,
    onQuit: () -> Unit,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onOpenWebsite: () -> Unit,
) {
    NativeMenuBar {
        Menu("WanAndroid") {
            Item(
                text = "外观与设置…",
                shortcut = NativeKeyShortcut(","),
                icon = NsMenuItemImage.SystemSymbol("gearshape"),
            ) {
                shellState.openSettings()
            }
            Separator()
            Item(
                text = "退出 WanAndroid",
                shortcut = NativeKeyShortcut("q"),
            ) {
                onQuit()
            }
        }

        Menu("导航") {
            Item(
                text = "首页",
                shortcut = NativeKeyShortcut("1"),
                icon = NsMenuItemImage.SystemSymbol("house"),
            ) {
                shellState.openHome()
            }
            Item(
                text = "广场",
                shortcut = NativeKeyShortcut("2"),
                icon = NsMenuItemImage.SystemSymbol("safari"),
            ) {
                shellState.openPlaza()
            }
            Item(
                text = "项目",
                shortcut = NativeKeyShortcut("3"),
                icon = NsMenuItemImage.SystemSymbol("square.grid.2x2"),
            ) {
                shellState.openProjects()
            }
            Item(
                text = "收藏",
                shortcut = NativeKeyShortcut("4"),
                icon = NsMenuItemImage.SystemSymbol("heart"),
            ) {
                shellState.openCollect()
            }
            Item(
                text = "积分",
                shortcut = NativeKeyShortcut("5"),
                icon = NsMenuItemImage.SystemSymbol("trophy"),
            ) {
                shellState.openCoinRank()
            }
            Item(
                text = "我的",
                shortcut = NativeKeyShortcut("6"),
                icon = NsMenuItemImage.SystemSymbol("person.crop.circle"),
            ) {
                shellState.openProfile()
            }
            Separator()
            Item(
                text = "全局搜索",
                shortcut = NativeKeyShortcut("k"),
                icon = NsMenuItemImage.SystemSymbol("magnifyingglass"),
            ) {
                shellState.openSearch()
            }
        }

        Menu("视图") {
            CheckboxItem(
                text = "显示侧边栏",
                checked = shellState.sidebarExpanded,
                onCheckedChange = { shellState.sidebarExpanded = it },
                shortcut = NativeKeyShortcut("\\"),
                icon = NsMenuItemImage.SystemSymbol("sidebar.left"),
            )
            CheckboxItem(
                text = "专注阅读模式",
                checked = shellState.readerFocused,
                onCheckedChange = { shellState.readerFocused = it },
                enabled = shellState.isReaderActive,
                shortcut = NativeKeyShortcut("f", command = true, shift = true),
                icon = NsMenuItemImage.SystemSymbol("arrow.up.left.and.arrow.down.right"),
            )
            Item(
                text = "刷新当前列表",
                shortcut = NativeKeyShortcut("r"),
                icon = NsMenuItemImage.SystemSymbol("arrow.clockwise"),
            ) {
                shellState.triggerRefresh()
            }
            Separator()
            Menu("外观主题") {
                RadioButtonItem(
                    text = "跟随系统",
                    selected = darkThemeConfig == DarkThemeConfig.FOLLOW_SYSTEM,
                    onClick = { shellState.setTheme(DarkThemeConfig.FOLLOW_SYSTEM) },
                )
                RadioButtonItem(
                    text = "浅色模式",
                    selected = darkThemeConfig == DarkThemeConfig.LIGHT,
                    onClick = { shellState.setTheme(DarkThemeConfig.LIGHT) },
                )
                RadioButtonItem(
                    text = "深色模式",
                    selected = darkThemeConfig == DarkThemeConfig.DARK,
                    onClick = { shellState.setTheme(DarkThemeConfig.DARK) },
                )
            }
        }

        MenuWindow("窗口") {
            Item(
                text = "最小化",
                shortcut = NativeKeyShortcut("m"),
            ) {
                onMinimize()
            }
            Item(text = "缩放") {
                onToggleMaximize()
            }
            Separator()
            Item(
                text = "进入/退出全屏",
                shortcut = NativeKeyShortcut("f", command = true, control = true),
            ) {
                onToggleFullscreen()
            }
        }

        MenuHelp("帮助") {
            Item(
                text = "访问玩 Android 官网",
                icon = NsMenuItemImage.SystemSymbol("globe"),
            ) {
                onOpenWebsite()
            }
        }
    }
}
