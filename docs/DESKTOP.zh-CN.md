# 桌面端指南 (Nucleus 3)

[English](DESKTOP.md) | **简体中文**

桌面端应用（`:desktopApp`）将共享的 Compose Multiplatform / Material 3 界面（`:shared`）与 **Nucleus 3**（`3.0.1`）深度结合，在 **macOS**、**Windows** 与 **Linux** 上提供原生窗口装饰、系统背景材质、原生菜单栏、全局快捷键以及原生安装包分发能力。

---

## 1. Nucleus 3 窗口外壳与系统集成

相关实现位于 `desktopApp/src/main/kotlin/org/lazy/wanandroid/main.kt` 与 `DesktopMenuBar.kt`：

- **窗口架构**：使用 `DecoratedWindow`（默认尺寸 `1320×860`，最小尺寸 `860×620`）配合 `WindowScaffold` 与 `TitleBarPlacement.Overlay(passThroughToContent = true)` 打造一体式无界标题栏。
- **macOS**：
  - 启用大圆角窗口样式（`macOSLargeCornerRadius()`）、动态避让红绿灯控制按钮区域（`LocalWindowChromeInsets`），并在全屏状态下自动隐藏覆盖式标题栏。
  - 侧边栏应用系统毛玻璃区域材质（`WindowGlassRegionKind.Sidebar`、`useTranslucentSidebar = true`）。
  - 集成由 `nucleus.menu-macos` 驱动的原生菜单栏（`DesktopNativeMenuBar`），配合 SF Symbols 与系统级快捷键（包含 `WanAndroid`、`导航`、`视图`、`窗口`、`帮助` 五组菜单）。
- **Windows**：
  - 启用 `WindowsBackdrop(WindowsBackdropStyle.Mica)` 云母背景、半透明侧边栏以及右上角原生窗口控制按钮（`WindowControls`）。
- **Linux**：
  - 通过 `rememberLinuxButtonLayout()` 自动适配当前桌面环境的窗口按钮位置（居左或居右）。

---

## 2. 自适应工作区与内嵌阅读器

相关实现位于 `shared/src/jvmMain/kotlin/org/lazy/wanandroid/DesktopApp.kt` 与 `ArticleScreen.kt`：

- **可折叠侧边栏**：展开宽度为 `228dp`；当窗口宽度小于 `1020dp` 时自动收起，恢复至 `1160dp` 及以上时自动展开。侧边栏分区展示“探索发现”（首页、广场、项目）、“我的空间”（收藏并显示数量角标、积分、我的）、底部账号状态入口及“外观与设置”。
- **双栏分屏工作区**：基于 `ListDetailSceneStrategy` 动态计算分栏指令——当工作区内容宽度 `>= 840dp` 且未开启专注阅读模式时，文章列表与阅读详情页自动并排显示。
- **内嵌 WebView 阅读器**：基于 `ComposeNativeWebview` 构建，顶部阅读工具栏集成了网页后退/前进、刷新、收藏切换、复制文章链接、在系统浏览器打开、专注阅读模式切换与关闭按钮（`Esc`）；同时支持原生右键上下文菜单（`ArticleContextMenu.jvm.kt`）、桌面垂直滚动条（`FeedVerticalScrollbar.jvm.kt`）与 `NativePopupLayers` 悬浮提示托管。

---

## 3. 全局快捷键参考

| 操作 | macOS | Windows / Linux |
| --- | --- | --- |
| 全局搜索 | `⌘K` | `Ctrl+K` |
| 切换 首页 / 广场 / 项目 | `⌘1` / `⌘2` / `⌘3` | `Ctrl+1` / `Ctrl+2` / `Ctrl+3` |
| 切换 收藏 / 积分 / 我的 | `⌘4` / `⌘5` / `⌘6` | `Ctrl+4` / `Ctrl+5` / `Ctrl+6` |
| 打开外观与设置 | `⌘,` | `Ctrl+,` |
| 展开 / 收起侧边栏 | `⌘\` 或 `⌘B` | `Ctrl+\` 或 `Ctrl+B` |
| 刷新当前列表 | `⌘R` 或 `F5` | `Ctrl+R` 或 `F5` |
| 切换专注阅读模式（需处于文章阅读页） | `⌘⇧F` | `Ctrl+Shift+F` |
| 退出专注阅读 / 返回上一级 | `Esc` | `Esc` |

---

## 4. 运行、打包与 GraalVM Native Image

> [!NOTE]
> 常规 JVM 运行与打包均使用 **JDK 21**。Nucleus 不支持跨操作系统交叉打包桌面安装程序，请在对应目标系统上分别执行 `packageDmg`（macOS）、`packageNsis`（Windows）或 `packageDeb`（Linux）。`desktopApp/build.gradle.kts` 已配置 `cleanupNativeLibs = true` 与 `modules("java.prefs")`，以支持 JVM 端 `PreferencesSettings` 的本地持久化。

### 在 JVM 上运行

```sh
# 标准 JVM 模式启动
./gradlew :desktopApp:run

# 启用 Compose Hot Reload 热重载启动
./gradlew :desktopApp:hotRun
```

### 打包 JVM 安装包

```sh
# 为当前宿主操作系统打包安装程序（DMG / NSIS / DEB）
./gradlew :desktopApp:packageDistributionForCurrentOS

# 生成 Release 优化版安装包
./gradlew :desktopApp:packageReleaseDistributionForCurrentOS

# 指定平台打包任务
./gradlew :desktopApp:packageDmg    # macOS
./gradlew :desktopApp:packageNsis   # Windows
./gradlew :desktopApp:packageDeb    # Linux
```

### GraalVM 25 Native Image

Nucleus 仅在执行 Native Image 相关任务时自动准备 **GraalVM Community 25** 工具链：

```sh
# 使用快编模式（-Ob）编译原生二进制并立即运行
./gradlew :desktopApp:runGraalvmNative

# 构建完整的原生可执行分发目录或系统安装包
./gradlew :desktopApp:createGraalvmNativeDistributable
./gradlew :desktopApp:packageGraalvmNativeDistributionForCurrentOS

# 可选：针对本机 CPU 架构优化原生二进制指令集
./gradlew :desktopApp:packageGraalvmNativeDistributionForCurrentOS -PnativeMarch=native
```
