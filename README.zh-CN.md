# WanAndroid

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4?logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/compose-multiplatform/)
[![Nucleus Desktop](https://img.shields.io/badge/Nucleus%20Desktop-3.0.1-1F2937)](https://github.com/NucleusFramework/Nucleus)
[![SwiftUI](https://img.shields.io/badge/SwiftUI-iOS%2018.2%2B-F05138?logo=swift&logoColor=white)](https://developer.apple.com/xcode/swiftui/)
[![React](https://img.shields.io/badge/React-18%20%2B%20TypeScript%205.8-61DAFB?logo=react&logoColor=20232A)](https://react.dev/)
[![Platforms](https://img.shields.io/badge/Platforms-Android%20%7C%20Desktop%20%7C%20iOS%20%7C%20Web-10B981)](#平台与-ui-矩阵)

[English](README.md) | **简体中文**

基于 Kotlin Multiplatform 构建的 [WanAndroid](https://www.wanandroid.com/)（玩 Android）开发者社区跨平台客户端。项目在 **Android**、**桌面端（macOS、Windows、Linux）**、**iOS** 与 **Web** 四端共享不依赖 UI 框架的业务逻辑、会话持久化、分页策略与领域状态，同时为每个平台提供原生体验的界面层。

---

## 平台与 UI 矩阵

| 目标平台 | 模块 | UI 技术栈 | 状态与导航 | 文章阅读器 |
| --- | --- | --- | --- | --- |
| **Android** (API 24+) | `:androidApp` + `:shared` | Compose Multiplatform + Material 3 Expressive（`HorizontalFloatingToolbar`、`PullToRefreshBox`、Adaptive 自适应面板） | Koin + AndroidX `ViewModel` + Paging 3 + Navigation 3 | 应用内 `ComposeNativeWebview` |
| **桌面端** (macOS, Windows, Linux) | `:desktopApp` + `:shared` | Compose Multiplatform + Nucleus 3（`DecoratedWindow`、macOS 毛玻璃侧边栏与原生菜单栏、Windows Mica、Linux 窗口按钮适配） | Koin + `DesktopShellState` + Paging 3 + Navigation 3 双栏工作区 | 内嵌 `ComposeNativeWebview`（带阅读工具栏与专注阅读模式） |
| **iOS** (18.2+, arm64) | `iosApp` + `:sharedLogic` | 原生 SwiftUI（`TabView` 支持 iOS 26 搜索标签与 Liquid Glass 渐进增强、`List.refreshable`） | `WanAndroidStore`（`@MainActor`）订阅 `SharedLogic.framework` JSON 状态快照 | `SFSafariViewController` + 系统分享面板 |
| **Web** (现代浏览器) | `webApp` + `:sharedLogic` | React 18 + TypeScript + 语义化 HTML/CSS + Vite 7（无 Wasm/Canvas 运行时） | `useWanAndroid` Hook 消费 `@JsExport WanAndroidWebClient` + Hash 路由 | 新标签页安全打开（`noopener noreferrer`，校验 `http(s)` URL） |

---

## 架构概览

```mermaid
flowchart TB
    API["WanAndroid 开放 API"]
    SL["sharedLogic (KMP 核心层: Ktor 3, PersistentCookiesStorage, Ksoup, ArticleFeedPolicy, FeedStore, WanAndroidClient / WanAndroidWebClient)"]
    SH["shared (Compose Multiplatform UI: Koin 4, SessionRepository, Paging 3, Navigation 3, Material 3 + MaterialKolor + Coil 3)"]
    AND["androidApp (Android 入口)"]
    DSK["desktopApp (Nucleus 3 桌面外壳)"]
    IOS["iosApp (SwiftUI + SharedLogic.framework)"]
    WEB["webApp (React 18 + Vite 7 + Kotlin/JS)"]

    API --> SL
    SL --> SH
    SH --> AND
    SH --> DSK
    SL --> IOS
    SL --> WEB
```

### 为什么将 `:sharedLogic` 与 `:shared` 拆分

- **`:sharedLogic`** 面向 `android`、`jvm`、`iosArm64`、`iosSimulatorArm64` 与 `js` 目标平台编译，完全不依赖 Compose、AndroidX Lifecycle、Paging 3 或 Koin。`iosApp` 将其作为静态 `SharedLogic.framework` 引入，`webApp` 则直接消费生成的 ES 模块（`WanAndroidWebClient`）及配套 TypeScript 类型声明。
- **`:shared`** 面向 `android` 与 `jvm`，通过 `api(projects.sharedLogic)` 向上构建共享的 Compose Multiplatform Material 3 Expressive 界面、Navigation 3 路由、Paging 3 `PagingSource` 分页管道、Koin 依赖注入以及内嵌 `ComposeNativeWebview` 阅读器。

完整架构设计与不变量说明请参阅 [docs/ARCHITECTURE.zh-CN.md](docs/ARCHITECTURE.zh-CN.md)。

---

## 核心特性

- **内容流与发现**：首页集成 `BannerCarousel` 轮播图与置顶（`top`）文章，同时提供社区广场与按分类浏览的开源项目列表（Android/桌面端通过 Coil 3 加载封面图，iOS 使用 `AsyncImage` 与兜底占位，Web 提供响应式项目卡片）。
- **热词搜索与历史记录**：支持热搜关键字推荐（`hotkey/json`）、关键字分页搜索以及本地持久化的搜索历史（最多保留 12 条，支持单条删除与一键清空）。
- **账号体系与会话持久化**：支持登录、注册、退出登录，并基于 `PersistentCookiesStorage` 自动恢复会话，在服务端返回 `AuthExpiredException`（`errorCode == -1001`）时自动清理过期凭证。
- **文章收藏（Bookmarks / Collect）**：在文章流、搜索结果与阅读器工具栏支持乐观 UI 收藏切换及失败回滚；提供独立的“我的收藏”页面，并支持站外链接收藏（`lg/collect/add/json`）。
- **积分与排行榜（Coins）**：支持查看个人等级、全站排名与总积分、全站积分排行榜（`coin/rank`）以及分页的个人积分获取明细（`lg/coin/list`）。
- **自适应布局与主题系统**：支持跟随系统 / 浅色 / 深色主题持久化、MaterialKolor `6.1.0` 动态配色、Material 3 Adaptive 单双栏自适应切换，以及完备的桌面端快捷键（`⌘K` / `Ctrl+K`、`⌘1`–`⌘6`、`⌘\`、`⌘⇧F`、`⌘R` / `F5`）。

---

## 仓库目录结构

```text
.
├── androidApp/          # Android 应用入口（MainActivity、Application）
├── desktopApp/          # Nucleus 3 桌面端窗口外壳、macOS 原生菜单栏、打包与 GraalVM 配置
├── iosApp/              # 原生 SwiftUI iOS 客户端（引入 SharedLogic.framework）
├── webApp/              # React 18 + TypeScript + Vite 7 客户端与 nginx 反向代理模板
├── shared/              # 共享 Compose Multiplatform UI、ViewModel、Paging 3、Navigation 3、Koin DI
├── sharedLogic/         # 无 UI 依赖的 KMP 网络层、Cookie 存储、FeedStore 及原生/JS 桥接层
├── docs/                # 架构设计、接口与分页规范、桌面端构建与快捷键指南
├── gradle/              # Gradle Wrapper（9.5.0）与版本目录（libs.versions.toml）
└── package.json         # 根目录 npm workspace，统一编排 Kotlin/JS 库与 webApp 构建
```

---

## 快速开始

### 环境要求

- **JDK 21**（仓库自带 Gradle 9.5.0 Wrapper；GraalVM 25 Community 仅在执行 Native Image 任务时由 Nucleus 自动拉取）
- **Android SDK 37**（用于构建 `:androidApp` 及 Android 库目标）
- **Node.js >= 22.12**（用于 `webApp` 与根目录 npm workspace 脚本）
- **Xcode**（含 **iOS 18.2+** SDK，仅在 macOS 上构建 `iosApp` 时需要）

### 各平台运行与构建命令

#### Android

```sh
./gradlew :androidApp:assembleDebug
```

#### 桌面端（JVM）

```sh
# 使用 JDK 21 启动桌面应用
./gradlew :desktopApp:run

# 为当前操作系统打包原生安装包（macOS 生成 DMG，Windows 生成 NSIS，Linux 生成 DEB）
./gradlew :desktopApp:packageDistributionForCurrentOS
```

Compose Hot Reload、桌面端快捷键与 GraalVM Native Image 构建说明请参阅 [docs/DESKTOP.zh-CN.md](docs/DESKTOP.zh-CN.md)。

#### Web

```sh
# 首次初始化：编译 Kotlin/JS sharedLogic 包并安装 npm workspace 依赖
npm run setup:web

# 启动 Vite 开发服务器 http://127.0.0.1:8080（自动将 /api/ 代理至 https://wanandroid.com）
npm start

# 生产构建（重新生成 sharedLogic JS 产物、执行 tsc 类型检查并输出 webApp/dist）
npm run build:web
npm run preview   # 启动生产预览服务器 http://127.0.0.1:8081
```

> [!IMPORTANT]
> 由于玩 Android 上游接口未开放浏览器 CORS 跨域头，生产环境必须配置同源 `/api/` 反向代理转发至 `https://www.wanandroid.com/` 并重写 Cookie 域名与路径。详见 [webApp/README.zh-CN.md](webApp/README.zh-CN.md) 与 [webApp/deploy/nginx.conf](webApp/deploy/nginx.conf)。

#### iOS

使用 Xcode 打开 `iosApp/iosApp.xcodeproj`，选择 `iosApp` scheme 与模拟器或真机运行即可。Xcode 的 `Compile Kotlin Framework` 构建阶段会自动执行 `:sharedLogic:embedAndSignAppleFrameworkForXcode`。

```sh
# 也可以通过命令行手动编译模拟器 Framework 后打开 Xcode 工程
./gradlew :sharedLogic:linkDebugFrameworkIosSimulatorArm64
open iosApp/iosApp.xcodeproj
```

无界面 `xcodebuild` 构建命令及 Android Studio 构建阶段注意事项请参阅 [iosApp/README.zh-CN.md](iosApp/README.zh-CN.md)。

---

## 测试与验证

所有共享模块单测均基于 Ktor `MockEngine` 与可控的 `ArticleService` 测试替身在离线环境下确定性运行：

```sh
# 运行共享业务逻辑与 Paging/ViewModel 单元测试（JVM + Node.js）
./gradlew :sharedLogic:jvmTest :sharedLogic:jsNodeTest :shared:jvmTest

# 运行 iOS 模拟器单元测试（需在 macOS 安装对应模拟器运行时）
./gradlew :sharedLogic:iosSimulatorArm64Test

# 编译校验 Android、桌面端及 Web TypeScript / 生产构建
./gradlew :androidApp:assembleDebug :desktopApp:compileKotlin
npm run build:web
```

---

## 相关文档

- [架构设计指南](docs/ARCHITECTURE.zh-CN.md) — 模块边界、双轨状态分发模型、Cookie/会话持久化及并发与清理不变量。
- [接口与数据规范](docs/API_AND_DATA.zh-CN.md) — 玩 Android 接口映射、0-based / 1-based 分页起点、末页判定、错误恢复与 Web 代理契约。
- [桌面端指南 (Nucleus 3)](docs/DESKTOP.zh-CN.md) — Nucleus 3 窗口外壳、系统原生集成、双栏阅读器、快捷键与打包/GraalVM 构建。
- [iOS 端说明](iosApp/README.zh-CN.md) — SwiftUI 页面实现、iOS 26 渐进增强、Xcode 构建阶段与 `WanAndroidStore`。
- [Web 端说明](webApp/README.zh-CN.md) — React + Kotlin/JS 本地开发、无障碍支持与 nginx 部署配置。

---

## 致谢

内容与接口由 [WanAndroid](https://www.wanandroid.com/) 开发者社区及 [玩 Android 开放 API](https://www.wanandroid.com/blog/show/2) 提供支持。
