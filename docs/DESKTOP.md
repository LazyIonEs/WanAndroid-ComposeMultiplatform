# Desktop Guide (Nucleus 3)

**English** | [简体中文](DESKTOP.zh-CN.md)

The desktop client (`:desktopApp`) pairs the shared Compose Multiplatform / Material 3 UI (`:shared`) with **Nucleus 3** (`3.0.1`) to deliver native window chrome, platform backdrops, native menus, keyboard shortcuts, and native OS packaging across **macOS**, **Windows**, and **Linux**.

---

## 1. Nucleus 3 Shell & OS Integrations

Implemented in `desktopApp/src/main/kotlin/org/lazy/wanandroid/main.kt` and `DesktopMenuBar.kt`:

- **Window Shell**: `DecoratedWindow` (`1320×860` default, `860×620` minimum) inside `WindowScaffold` with `TitleBarPlacement.Overlay(passThroughToContent = true)`.
- **macOS**:
  - Large window corner radius (`macOSLargeCornerRadius()`), traffic-light inset awareness (`LocalWindowChromeInsets`), and auto-hiding overlay title bar in fullscreen.
  - Translucent `WindowGlassRegionKind.Sidebar` sidebar (`useTranslucentSidebar = true`).
  - Native macOS menu bar (`DesktopNativeMenuBar`) powered by `nucleus.menu-macos` with SF Symbols and native shortcuts (`WanAndroid`, `导航`, `视图`, `窗口`, `帮助`).
- **Windows**:
  - `WindowsBackdrop(WindowsBackdropStyle.Mica)` window backdrop, translucent sidebar, and native right-aligned `WindowControls`.
- **Linux**:
  - Dynamic left/right window-control placement via `rememberLinuxButtonLayout()`.

---

## 2. Adaptive Workspace & Embedded Reader

Implemented in `shared/src/jvmMain/kotlin/org/lazy/wanandroid/DesktopApp.kt` and `ArticleScreen.kt`:

- **Collapsible Sidebar**: `228dp` expanded width; automatically collapses when the window narrows below `1020dp` and re-expands at `1160dp+`. Displays separate substacks for Explore (`Home`, `Plaza`, `Projects`), My Space (`Bookmarks` with badge count, `Points`, `Profile`), Account footer, and `Appearance & Settings`.
- **Two-Pane Split Workspace**: Uses `ListDetailSceneStrategy` with a responsive directive—when workspace content width is `>= 840dp` (and Focus Reader Mode is off), feeds and article details render side-by-side.
- **Embedded WebView Reader**: Powered by `ComposeNativeWebview` with a compact reader toolbar offering Web Back/Forward, Reload, Bookmark toggle, Copy Link, Open in System Browser, Focus Reader Mode toggle, and Close (`Esc`).
- **Desktop Ergonomics**: Native right-click context menu (`ArticleContextMenu.jvm.kt`), desktop vertical scrollbars (`FeedVerticalScrollbar.jvm.kt`), and `NativePopupLayers` tooltip hosting.

---

## 3. Keyboard Shortcuts

| Action | macOS | Windows / Linux |
| --- | --- | --- |
| Global Search | `⌘K` | `Ctrl+K` |
| Home / Plaza / Projects | `⌘1` / `⌘2` / `⌘3` | `Ctrl+1` / `Ctrl+2` / `Ctrl+3` |
| Bookmarks / Points / Profile | `⌘4` / `⌘5` / `⌘6` | `Ctrl+4` / `Ctrl+5` / `Ctrl+6` |
| Appearance & Settings | `⌘,` | `Ctrl+,` |
| Toggle Sidebar | `⌘\` or `⌘B` | `Ctrl+\` or `Ctrl+B` |
| Refresh Current Feed | `⌘R` or `F5` | `Ctrl+R` or `F5` |
| Toggle Focus Reader Mode (while reading an article) | `⌘⇧F` | `Ctrl+Shift+F` |
| Exit Focus Reader Mode / Navigate Back | `Esc` | `Esc` |

---

## 4. Running, Packaging & GraalVM Native Image

> [!NOTE]
> Regular JVM runs and packaging use **JDK 21**. Nucleus does not cross-compile OS installers—run `packageDmg` on macOS, `packageNsis` on Windows, and `packageDeb` on Linux. Note that `cleanupNativeLibs = true` and `modules("java.prefs")` are configured in `desktopApp/build.gradle.kts` to support JVM `PreferencesSettings`.

### Run on JVM

```sh
# Standard JVM launch
./gradlew :desktopApp:run

# Launch with Compose Hot Reload
./gradlew :desktopApp:hotRun
```

### Package JVM Installers

```sh
# Package for the current host OS (DMG / NSIS / DEB)
./gradlew :desktopApp:packageDistributionForCurrentOS

# Release-optimized package for the current host OS
./gradlew :desktopApp:packageReleaseDistributionForCurrentOS

# OS-specific installer tasks
./gradlew :desktopApp:packageDmg    # macOS
./gradlew :desktopApp:packageNsis   # Windows
./gradlew :desktopApp:packageDeb    # Linux
```

### GraalVM 25 Native Image

Nucleus automatically provisions **GraalVM Community 25** only when executing native-image tasks:

```sh
# Quick-build native image (-Ob) and run locally
./gradlew :desktopApp:runGraalvmNative

# Build full native distributable / OS installer
./gradlew :desktopApp:createGraalvmNativeDistributable
./gradlew :desktopApp:packageGraalvmNativeDistributionForCurrentOS

# Optional: optimize native binary for the host CPU architecture
./gradlew :desktopApp:packageGraalvmNativeDistributionForCurrentOS -PnativeMarch=native
```
