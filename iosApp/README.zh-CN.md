# WanAndroid iOS

[English](README.md) | **简体中文**

iOS 客户端基于原生 **SwiftUI** 构建，底层通过不依赖 UI 框架的 `SharedLogic` Kotlin Multiplatform 框架（`SharedLogic.framework`）驱动核心逻辑。Swift 层负责页面导航、外观偏好与交互呈现；网络请求、Cookie 持久化、分页游标、搜索历史、收藏状态与积分数据全部托管在 `:sharedLogic` 中。

---

## 功能与页面

- **首页（`ArticleFeedView`）**：包含 `BannerCarouselView` 轮播图、置顶（`top`）文章强调卡片、快捷频道入口、原生下拉刷新（`List.refreshable`）与列表末尾 `onAppear` 自动分页。
- **广场与项目（`ArticleFeedView`）**：社区广场与开源项目分类列表，项目卡片通过 `AsyncImage` 加载远程封面并在加载失败或无障碍大字体模式下优雅降级为图标占位与文字优先排版。
- **全局搜索（`SearchView`）**：集成热搜词推荐、本地搜索历史管理与分页关键字查询。
- **个人中心、收藏与积分（`ProfileView`、`CollectListView`、`CoinRankView`、`AuthSheetView`）**：支持登录/注册弹窗、个人积分与全站排名概览、我的收藏（支持站外链接收藏及列表左/右滑取消收藏）、积分排行榜与明细，以及“跟随系统 / 浅色 / 深色”外观切换。
- **阅读器与 iOS 26 渐进增强**：文章详情使用 `SFSafariViewController` 打开，并支持长按文章调起系统分享面板与收藏操作。在 **iOS 26+** 系统上自动启用 `Tab(role: .search)`、`.tabBarMinimizeBehavior(.onScrollDown)` 与 `.glassEffect` 悬浮提示；在 iOS 18 上则优雅回退为悬浮搜索按钮与 `.regularMaterial` 材质。

---

## 环境要求与运行方式

1. 安装 **Xcode** 及 **iOS 18.2+** SDK 与模拟器运行时（Kotlin 目标支持 `iosArm64` 真机与 `iosSimulatorArm64` Apple Silicon 模拟器）。
2. 确保已配置根 [README.zh-CN.md](../README.zh-CN.md) 中所述的 **JDK 21** 与 Android SDK 基础构建条件。
3. 打开 `iosApp/iosApp.xcodeproj`，选择 `iosApp` scheme 与目标模拟器或真机即可运行。Xcode 的 `Compile Kotlin Framework` 构建阶段会自动调用 `:sharedLogic:embedAndSignAppleFrameworkForXcode`。
4. 若需部署到真机，请在 Target 的 **Signing & Capabilities** 中配置您的开发团队（Development Team）。

也可以在仓库根目录通过命令行执行无签名模拟器构建：

```sh
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp \
  -configuration Debug -sdk iphonesimulator \
  -destination 'generic/platform=iOS Simulator' \
  -derivedDataPath /tmp/wanandroid-ios-build CODE_SIGNING_ALLOWED=NO build
```

---

## Android Studio 与 Xcode 构建阶段说明

`Compile Kotlin Framework` 脚本阶段始终会增量执行 `:sharedLogic:embedAndSignAppleFrameworkForXcode`，包括在 Android Studio 传入 `OVERRIDE_KOTLIN_BUILD_IDE_SUPPORTED=YES` 环境变量的场景。请确保该构建阶段保持在 `Compile Sources` **之前**，并保留 [Configuration/Config.xcconfig](Configuration/Config.xcconfig) 中的框架搜索路径配置：

```text
$(SRCROOT)/../sharedLogic/build/xcode-frameworks/$(CONFIGURATION)/$(SDK_NAME)
```

这样可以保证 Swift 始终链接到最新的 `SharedLogic.framework`，无需手动预编译框架或清理 IDE 缓存。

---

## 状态管理与生命周期

- **`WanAndroidStore`（`@MainActor`）**：订阅 `WanAndroidClient.watch` 推送的 JSON 快照并解码为不可变的 `NativeAppState`，在 `deinit` 中自动关闭订阅并释放底层客户端。
- **会话与外观持久化**：`SharedLogic` 通过 `NSUserDefaults.standardUserDefaults`（`IosSessionStorage`）持久化登录 Cookie 与搜索历史；外观偏好由 `@AppStorage("appearance")` 存储在本地。
- **下拉刷新与分页机制**：每次 `List.refreshable` 都会监听对应分区的状态流直至加载结束；分页后列表行标识同步刷新，确保即便某页接口返回空数据但 `hasMore` 仍为 `true` 时 SwiftUI 也能继续触发下一页加载。
- **异常处理**：分页请求失败后会暂停自动加载并保留已有文章，直到用户点击重试或手动下拉刷新。
