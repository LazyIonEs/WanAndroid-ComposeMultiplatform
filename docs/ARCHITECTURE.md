# Architecture Guide

**English** | [简体中文](ARCHITECTURE.zh-CN.md)

WanAndroid splits shared code into two Kotlin Multiplatform library modules so every platform gets native ergonomics without duplicating networking, cookie persistence, pagination cursors, or business rules.

---

## 1. Module Dependency Graph & Targets

| Module | Kotlin Targets | Core Dependencies | Role |
| --- | --- | --- | --- |
| `:sharedLogic` | `android`, `jvm`, `iosArm64`, `iosSimulatorArm64` (static `SharedLogic.framework`), `js` (`browser` + `nodejs`, ES2015 + `.d.ts`) | Coroutines, Serialization JSON, Ktor 3 (`OkHttp`, `Darwin`, `Js`), Ksoup | UI-independent API client, cookie/session persistence, HTML sanitization, paging policy, `FeedStore`, and native/JS bridges |
| `:shared` | `android`, `jvm` | `api(projects.sharedLogic)`, Compose Multiplatform `1.13.0`, Material 3 + Adaptive, Navigation 3, Paging 3, Lifecycle ViewModel, Koin `4.2.2`, MaterialKolor `6.1.0`, Coil `3.6.3`, Multiplatform Settings `1.3.0`, `ComposeNativeWebview` `1.0.3` | Shared Compose UI, `ViewModel`s, Paging 3 `PagingSource`s, `SessionRepository`, Koin DI graph, and `DesktopApp` shell |
| `:androidApp` | `android` | `:shared`, `androidx.activity.compose`, Koin Android | `MainActivity` & `WanAndroidApp` entry point |
| `:desktopApp` | `jvm` | `:shared`, Nucleus `3.0.1` (`nucleus.application`, `window-runtime`, `core-runtime`, `darkmode-detector`, `menu-macos`) | Desktop `DecoratedWindow`, OS title bar/glass/Mica integration, macOS native menu bar, installers, and GraalVM Native Image |
| `iosApp` | iOS (`arm64` / Simulator `arm64`, iOS 18.2+) | `SharedLogic.framework` | Native SwiftUI views, `WanAndroidStore`, `SFSafariViewController` reader |
| `webApp` | Modern browsers | `sharedLogic` ES module (`WanAndroidWebClient`), React 18, TypeScript 5.8, Vite 7 | Semantic HTML/CSS web app, hash router, `IntersectionObserver` pagination |

---

## 2. Dual State-Delivery Model

Rather than forcing iOS and Web onto a single UI runtime or duplicating API logic per platform, `:sharedLogic` supports two consumption models on top of the exact same `ArticleService` (`NetworkDataSource`) and `ArticleFeedPolicy`:

### Compose Targets (`:androidApp`, `:desktopApp`)

- **Networking & Sessions**: `Koin` injects `SessionStorage` (backed by `SettingsSessionStorage`), `ArticleService`, `PreferencesRepository`, and `SessionRepository`.
- **Pagination**: Feature `ViewModel`s (`FeedViewModel`, `SearchViewModel`, `CollectViewModel`, `CoinViewModel`) build Paging 3 pipelines (`PagingSource -> Pager -> cachedIn(viewModelScope)`), sharing `articleFirstPage`, `hasMorePages`, `feedKey`, `collectArticleId`, and Ksoup display decoders with `:sharedLogic`.
- **Navigation**: Jetpack Navigation 3 (`NavigationState`, `Navigator`) powers both mobile and desktop layouts:
  - Mobile (`App.kt`) uses a `HorizontalFloatingToolbar` and `NavDisplay` with `rememberListDetailSceneStrategy`.
  - Desktop (`DesktopApp.kt`) uses `toCurrentSubStackEntries` so each top-level sidebar destination keeps an independent navigation substack inside the workspace pane alongside a `ListDetailSceneStrategy` split-pane reader.

### Native Bridge Targets (`iosApp`, `webApp`)

- **`FeedStore`**: Owns a single `MutableStateFlow<WanAndroidState>` mutated on `Dispatchers.Main.immediate`. It manages home/plaza/project feeds, banners, hot keys, search + search history, authentication, bookmarks, and coin rank/history.
- **`WanAndroidClient` & `WanAndroidWebClient`**:
  - `WanAndroidClient` wraps `FeedStore` with imperative actions (`start`, `refresh`, `loadMore`, `selectProject`, `search`, `login`, `register`, `logout`, `toggleCollect`, `collectExternal`, `refreshCoinRank`, etc.) and `watch(onState: (String) -> Unit): StateSubscription`.
  - `WanAndroidWebClient` (`@JsExport` in `jsMain`) exposes the same surface to TypeScript/React, returning a `() -> Unit` unsubscribe closure from `watch`.
- **Why JSON Snapshots?** Emitting serialized `WanAndroidState` JSON snapshots over a narrow bridge eliminates Kotlin/Native Objective-C/Swift generic erasure issues and Kotlin/JS collection/sealed-class interop boilerplate. Swift (`WanAndroidStore`) and React (`useWanAndroid`) decode immutable snapshots and never re-implement pagination or auth state machines.

---

## 3. Session, Cookie & Preference Persistence

`PersistentCookiesStorage` implements Ktor's `CookiesStorage` and serializes cookie records (`wanandroid_cookies_v1`) into `SessionStorage`, matching hosts/paths and pruning expired cookies automatically:

| Context | `SessionStorage` Implementation | Backing Store |
| --- | --- | --- |
| `:shared` Android (Koin) | `SettingsSessionStorage` | `SharedPreferencesSettings` (`multiplatform-settings`) |
| `:shared` Desktop JVM (Koin) | `SettingsSessionStorage` | `PreferencesSettings` (`java.util.prefs` — `java.prefs` module included in Nucleus packaging) |
| `:sharedLogic` JVM (standalone) | `JvmSessionStorage` | `java.util.prefs.Preferences` |
| `:sharedLogic` Android (standalone) | `InMemorySessionStorage` | Process memory fallback |
| `:sharedLogic` iOS | `IosSessionStorage` | `NSUserDefaults.standardUserDefaults` |
| `:sharedLogic` Web (JS) | `BrowserSessionStorage` | `window.localStorage` (falls back to `InMemorySessionStorage` if storage is blocked) |

### Optimistic Bookmarks & Session Expiration

- **Optimistic Collect Toggle**: Both `SessionRepository` (`:shared`) and `FeedStore` (`:sharedLogic`) update `collectedIds` immediately on bookmark toggle and roll back the change (emitting an error/action message) if the network call fails.
- **Session Restoration & Expiry**: On startup, if `PersistentCookiesStorage.hasAuthCookies()` (or the stored session hint) indicates an active session, `userInfo()` is fetched to restore user and coin state. Any endpoint returning `errorCode == -1001` throws `AuthExpiredException`, which clears local auth cookies and resets user state cleanly.
- **UI Preferences**: Theme selection (`FOLLOW_SYSTEM`, `LIGHT`, `DARK`) is persisted by `PreferencesDataSource` on Android/Desktop, `@AppStorage("appearance")` on iOS, and `localStorage.getItem("wanandroid.theme")` on Web.

---

## 4. Concurrency, Deduplication & Sanitization Invariants

- **Cancellation & Generation Guards**:
  - In `FeedStore`, switching project categories (`selectProject`) or clearing search (`clearSearch`) cancels the active job and increments a section generation counter so even an uncancellable late response cannot overwrite the active category or search state.
  - In `:shared`, `FeedViewModel` uses `flatMapLatest` and invalidates/re-keys `PagingSource` instances on category or query changes.
- **Single-Pass HTML Sanitization**:
  - Upstream WanAndroid payloads contain HTML entities and highlight tags (for example `<em class='highlight'>` in search results).
  - `toDisplayArticle()`, `toDisplayCollectedArticle()`, `toDisplayCategory()`, `toDisplayBanner()`, and `toDisplayHotKey()` run `Ksoup.parse(...).text()` **once at network ingress**—never on already-displayed items—so literal angle-bracket strings in technical titles (such as `List<T>`) are never double-decoded on refresh or append.
- **Deduplication & Bookmark Targets**:
  - `Article.feedKey` deduplicates by `"id:<id>"` and falls back to `"link:<link>"` when `id` is absent.
  - `Article.collectArticleId` resolves `originId?.takeIf { it > 0 } ?: id` so bookmarking works consistently across main feeds and the My Bookmarks list.
