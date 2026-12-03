# WanAndroid iOS

**English** | [简体中文](README.zh-CN.md)

The iOS app provides a native **SwiftUI** interface backed by the UI-independent `SharedLogic` Kotlin Multiplatform framework (`SharedLogic.framework`). Swift owns navigation, appearance preferences, and presentation; networking, cookie persistence, pagination, search history, bookmarks, and coin state live in `:sharedLogic`.

---

## Features & Screens

- **Home (`ArticleFeedView`)**: `BannerCarouselView`, pinned (`top`) articles, quick navigation chips, pull-to-refresh (`List.refreshable`), and `onAppear` infinite pagination.
- **Plaza & Projects (`ArticleFeedView`)**: Community feed and categorized open-source project feeds with `AsyncImage` thumbnails (yielding gracefully to text at accessibility font sizes) and code-symbol fallbacks.
- **Search (`SearchView`)**: Trending hot keywords, local search history management, and paginated keyword search.
- **Profile, Bookmarks & Points (`ProfileView`, `CollectListView`, `CoinRankView`, `AuthSheetView`)**: Sign in / sign up modal sheet, user level/rank/points summary, saved bookmarks list (with external link bookmarking and swipe-to-unbookmark), global points leaderboard, personal point history, and System / Light / Dark appearance picker.
- **Article Reader & Progressive iOS 26 UI**: Articles open in `SFSafariViewController`, with long-press system share sheets and swipe/button bookmark actions. On **iOS 26+**, the app adopts `Tab(role: .search)`, `.tabBarMinimizeBehavior(.onScrollDown)`, and `.glassEffect` toast banners, falling back to a floating search button and `.regularMaterial` on iOS 18.

---

## Prerequisites & Run

1. Install **Xcode** with an **iOS 18.2+** SDK and simulator runtime (Kotlin targets support `iosArm64` devices and `iosSimulatorArm64` Apple Silicon simulators).
2. Ensure **JDK 21** and Android SDK build prerequisites from the root [README](../README.md) are configured.
3. Open `iosApp/iosApp.xcodeproj`, select the `iosApp` scheme and a simulator or device, then build & run. The Xcode `Compile Kotlin Framework` build phase invokes `:sharedLogic:embedAndSignAppleFrameworkForXcode` automatically.
4. For physical devices, configure your Development Team under **Signing & Capabilities**.

To run an unsigned simulator build from the repository root:

```sh
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp \
  -configuration Debug -sdk iphonesimulator \
  -destination 'generic/platform=iOS Simulator' \
  -derivedDataPath /tmp/wanandroid-ios-build CODE_SIGNING_ALLOWED=NO build
```

---

## Android Studio & Xcode Build Phase Notes

The `Compile Kotlin Framework` run-script phase always invokes the incremental `:sharedLogic:embedAndSignAppleFrameworkForXcode` task, including when Android Studio sets `OVERRIDE_KOTLIN_BUILD_IDE_SUPPORTED=YES`. Keeping this phase **before** `Compile Sources` and preserving `FRAMEWORK_SEARCH_PATHS` in [Configuration/Config.xcconfig](Configuration/Config.xcconfig):

```text
$(SRCROOT)/../sharedLogic/build/xcode-frameworks/$(CONFIGURATION)/$(SDK_NAME)
```

ensures Swift always links the up-to-date `SharedLogic.framework` without manual framework builds or cache cleanups.

---

## State & Lifecycle

- **`WanAndroidStore` (`@MainActor`)**: Subscribes to `WanAndroidClient.watch` and decodes immutable `NativeAppState` JSON snapshots. Both the primary subscription and client are closed in `deinit`.
- **Session & Theme Persistence**: `SharedLogic` persists session cookies and search history via `NSUserDefaults.standardUserDefaults` (`IosSessionStorage`). Appearance selection is stored in `@AppStorage("appearance")`.
- **Pull-to-Refresh & Pagination**: Each `List.refreshable` action awaits completion against state updates for its target section; row identity updates on page advances so SwiftUI re-evaluates `onAppear` even when an intermediate API page contains zero items while `hasMore` remains `true`.
- **Error Handling**: Failed pagination halts automatic loading until explicit retry while preserving already-loaded items.
