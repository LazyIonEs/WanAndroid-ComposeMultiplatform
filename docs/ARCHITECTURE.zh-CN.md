# 架构设计指南

[English](ARCHITECTURE.md) | **简体中文**

WanAndroid 将共享代码拆分为两个 Kotlin Multiplatform 库模块，使各个平台都能拥有贴合系统习惯的 UI 体验，同时无需重复实现网络请求、Cookie 持久化、分页游标与业务规则。

---

## 1. 模块依赖与目标平台

| 模块 | Kotlin 目标平台 | 核心依赖 | 职责定位 |
| --- | --- | --- | --- |
| `:sharedLogic` | `android`、`jvm`、`iosArm64`、`iosSimulatorArm64`（静态 `SharedLogic.framework`）、`js`（`browser` + `nodejs`，ES2015 + `.d.ts`） | Coroutines、Serialization JSON、Ktor 3（`OkHttp`、`Darwin`、`Js`）、Ksoup | 无 UI 依赖的 API 客户端、Cookie/会话持久化、HTML 文本清理、分页策略、`FeedStore` 以及原生/JS 桥接层 |
| `:shared` | `android`、`jvm` | `api(projects.sharedLogic)`、Compose Multiplatform `1.13.0`、Material 3 + Adaptive、Navigation 3、Paging 3、Lifecycle ViewModel、Koin `4.2.2`、MaterialKolor `6.1.0`、Coil `3.6.3`、Multiplatform Settings `1.3.0`、`ComposeNativeWebview` `1.0.3` | 共享 Compose UI、`ViewModel`、Paging 3 `PagingSource`、`SessionRepository`、Koin DI 图谱与 `DesktopApp` 外壳 |
| `:androidApp` | `android` | `:shared`、`androidx.activity.compose`、Koin Android | `MainActivity` 与 `WanAndroidApp` 应用入口 |
| `:desktopApp` | `jvm` | `:shared`、Nucleus `3.0.1`（`nucleus.application`、`window-runtime`、`core-runtime`、`darkmode-detector`、`menu-macos`） | 桌面端 `DecoratedWindow`、系统标题栏/毛玻璃/Mica 集成、macOS 原生菜单栏、安装包与 GraalVM Native Image |
| `iosApp` | iOS（`arm64` / 模拟器 `arm64`，iOS 18.2+） | `SharedLogic.framework` | 原生 SwiftUI 视图、`WanAndroidStore`、`SFSafariViewController` 阅读器 |
| `webApp` | 现代浏览器 | `sharedLogic` ES 模块（`WanAndroidWebClient`）、React 18、TypeScript 5.8、Vite 7 | 语义化 HTML/CSS Web 应用、Hash 路由、`IntersectionObserver` 无限滚动 |

---

## 2. 双轨状态分发模型

项目既没有强行要求 iOS 和 Web 迁就同一套 UI 运行时，也没有在各端重写 API 逻辑，而是让 `:sharedLogic` 基于统一的 `ArticleService`（`NetworkDataSource`）与 `ArticleFeedPolicy` 支撑两套状态消费模式：

### Compose 端（`:androidApp`、`:desktopApp`）

- **网络与会话**：通过 `Koin` 注入 `SessionStorage`（由 `SettingsSessionStorage` 实现）、`ArticleService`、`PreferencesRepository` 与 `SessionRepository`。
- **分页加载**：各功能 `ViewModel`（`FeedViewModel`、`SearchViewModel`、`CollectViewModel`、`CoinViewModel`）构建 Paging 3 管道（`PagingSource -> Pager -> cachedIn(viewModelScope)`），与 `:sharedLogic` 共享 `articleFirstPage`、`hasMorePages`、`feedKey`、`collectArticleId` 以及 Ksoup 解码函数。
- **导航体系**：移动端与桌面端共用 Jetpack Navigation 3（`NavigationState`、`Navigator`）：
  - 移动端（`App.kt`）使用悬浮导航栏 `HorizontalFloatingToolbar` 与 `NavDisplay`（配合 `rememberListDetailSceneStrategy`）。
  - 桌面端（`DesktopApp.kt`）通过 `toCurrentSubStackEntries` 为侧边栏的每个顶级频道保留独立的子栈状态，并在工作区内结合 `ListDetailSceneStrategy` 实现列表与文章详情双栏联动。

### 原生桥接端（`iosApp`、`webApp`）

- **`FeedStore`**：维护单一 `MutableStateFlow<WanAndroidState>`，所有状态变更均在 `Dispatchers.Main.immediate` 上串行调度，统一管理首页/广场/项目列表、Banner、热词、搜索与搜索历史、用户认证、收藏及积分榜单。
- **`WanAndroidClient` 与 `WanAndroidWebClient`**：
  - `WanAndroidClient` 对外暴露命令式操作（`start`、`refresh`、`loadMore`、`selectProject`、`search`、`login`、`register`、`logout`、`toggleCollect`、`collectExternal`、`refreshCoinRank` 等）以及 `watch(onState: (String) -> Unit): StateSubscription`。
  - `jsMain` 中的 `WanAndroidWebClient`（使用 `@JsExport` 导出）向 TypeScript/React 暴露完全一致的接口，其中 `watch` 直接返回 `() -> Unit` 取消订阅闭包。
- **为什么采用 JSON 快照？** 通过窄桥接接口推送序列化后的 `WanAndroidState` JSON 字符串，可以彻底规避 Kotlin/Native 导出到 Objective-C/Swift 时的泛型擦除问题以及 Kotlin/JS 集合/密封类的互操作样板代码。Swift（`WanAndroidStore`）与 React（`useWanAndroid`）只需解码不可变状态快照，不在 UI 层重复编写任何分页或认证状态机。

---

## 3. 会话、Cookie 与偏好设置持久化

`PersistentCookiesStorage` 实现了 Ktor 的 `CookiesStorage` 接口，将 Cookie 记录（`wanandroid_cookies_v1`）序列化到 `SessionStorage`，在每次读写时自动匹配域名/路径并剔除过期 Cookie：

| 运行上下文 | `SessionStorage` 实现 | 底层存储介质 |
| --- | --- | --- |
| `:shared` Android（Koin） | `SettingsSessionStorage` | `SharedPreferencesSettings`（`multiplatform-settings`） |
| `:shared` Desktop JVM（Koin） | `SettingsSessionStorage` | `PreferencesSettings`（`java.util.prefs`，Nucleus 打包已声明 `java.prefs` 模块） |
| `:sharedLogic` JVM（独立调用） | `JvmSessionStorage` | `java.util.prefs.Preferences` |
| `:sharedLogic` Android（独立调用） | `InMemorySessionStorage` | 进程内存兜底实现 |
| `:sharedLogic` iOS | `IosSessionStorage` | `NSUserDefaults.standardUserDefaults` |
| `:sharedLogic` Web（JS） | `BrowserSessionStorage` | `window.localStorage`（隐私模式或受限环境自动降级为 `InMemorySessionStorage`） |

### 乐观收藏更新与会话过期处理

- **乐观收藏切换**：`SessionRepository`（`:shared`）与 `FeedStore`（`:sharedLogic`）在用户点击收藏时都会立即更新 `collectedIds` 提供即时反馈；若网络请求失败则自动回滚状态并发送提示消息。
- **会话恢复与过期清理**：应用启动时，若 `PersistentCookiesStorage.hasAuthCookies()`（或本地会话标记）表明存在有效凭证，则自动请求 `userInfo()` 同步用户信息与积分。任意接口返回 `errorCode == -1001` 时统一抛出 `AuthExpiredException`，自动清除本地 Cookie 并将状态重置为未登录。
- **外观主题偏好**：主题配置（`FOLLOW_SYSTEM`、`LIGHT`、`DARK`）在 Android/桌面端由 `PreferencesDataSource` 持久化，在 iOS 由 `@AppStorage("appearance")` 保存，在 Web 由 `localStorage.getItem("wanandroid.theme")` 保存。

---

## 4. 并发竞态、去重与文本清理不变量

- **取消控制与代次（Generation）保护**：
  - 在 `FeedStore` 中切换项目分类（`selectProject`）或清空搜索（`clearSearch`）时，不仅会取消旧协程 `Job`，还会递增对应分区的代次计数，确保即使底层请求未响应取消、延迟返回结果，也绝不会覆盖当前激活分类或搜索状态。
  - 在 `:shared` 中，`FeedViewModel` 通过 `flatMapLatest` 切换分类流并在条件变更时使旧 `PagingSource` 失效。
- **单次入口 HTML 清理**：
  - 玩 Android 接口返回的标题或摘要可能包含 HTML 实体与搜索高亮标签（例如 `<em class='highlight'>`）。
  - `toDisplayArticle()`、`toDisplayCollectedArticle()`、`toDisplayCategory()`、`toDisplayBanner()` 与 `toDisplayHotKey()` 仅在**网络数据刚到达时**调用一次 `Ksoup.parse(...).text()`，绝不对已展示数据重复解码，避免将技术文章标题中的字面泛型尖括号（如 `List<T>`）误伤或二次解析。
- **去重键与收藏目标 ID 解析**：
  - `Article.feedKey` 优先使用 `"id:<id>"` 去重，当 `id` 缺失时回退为 `"link:<link>"`。
  - `Article.collectArticleId` 遵循 `originId?.takeIf { it > 0 } ?: id`，保证在主信息流与“我的收藏”列表中对同一篇文章执行收藏/取消收藏时目标 ID 一致。
