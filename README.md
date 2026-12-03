# WanAndroid

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4?logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/compose-multiplatform/)
[![Nucleus Desktop](https://img.shields.io/badge/Nucleus%20Desktop-3.0.1-1F2937)](https://github.com/NucleusFramework/Nucleus)
[![SwiftUI](https://img.shields.io/badge/SwiftUI-iOS%2018.2%2B-F05138?logo=swift&logoColor=white)](https://developer.apple.com/xcode/swiftui/)
[![React](https://img.shields.io/badge/React-18%20%2B%20TypeScript%205.8-61DAFB?logo=react&logoColor=20232A)](https://react.dev/)
[![Platforms](https://img.shields.io/badge/Platforms-Android%20%7C%20Desktop%20%7C%20iOS%20%7C%20Web-10B981)](#platform--ui-matrix)

**English** | [简体中文](README.zh-CN.md)

A cross-platform client for the [WanAndroid](https://www.wanandroid.com/) (`玩 Android`) developer community. It shares UI-independent Kotlin Multiplatform networking, session persistence, pagination policy, and domain state across **Android**, **Desktop (macOS, Windows, Linux)**, **iOS**, and **Web**, while pairing every target with an idiomatic UI layer.

---

## Platform & UI Matrix

| Target | Module | UI Toolkit | State & Navigation | Article Reader |
| --- | --- | --- | --- | --- |
| **Android** (API 24+) | `:androidApp` + `:shared` | Compose Multiplatform + Material 3 Expressive (`HorizontalFloatingToolbar`, `PullToRefreshBox`, Adaptive panes) | Koin + AndroidX `ViewModel` + Paging 3 + Navigation 3 | In-app `ComposeNativeWebview` |
| **Desktop** (macOS, Windows, Linux) | `:desktopApp` + `:shared` | Compose Multiplatform + Nucleus 3 (`DecoratedWindow`, macOS Glass sidebar & native menu bar, Windows Mica, Linux window controls) | Koin + `DesktopShellState` + Paging 3 + Navigation 3 split-pane workspace | Embedded `ComposeNativeWebview` with reader toolbar & focus mode |
| **iOS** (18.2+, arm64) | `iosApp` + `:sharedLogic` | Native SwiftUI (`TabView` with iOS 26 search-tab & Liquid Glass progressive enhancement, `List.refreshable`) | `WanAndroidStore` (`@MainActor`) observing `SharedLogic.framework` JSON snapshots | `SFSafariViewController` + system share sheet |
| **Web** (Modern browsers) | `webApp` + `:sharedLogic` | React 18 + TypeScript + semantic HTML/CSS + Vite 7 (no Wasm/Canvas runtime) | `useWanAndroid` hook consuming `@JsExport WanAndroidWebClient` + hash routing | New tab (`noopener noreferrer`) over validated `http(s)` URLs |

---

## Architecture Overview

```mermaid
flowchart TB
    API["WanAndroid Open API"]
    SL["sharedLogic (KMP Core: Ktor 3, PersistentCookiesStorage, Ksoup, ArticleFeedPolicy, FeedStore, WanAndroidClient / WanAndroidWebClient)"]
    SH["shared (Compose Multiplatform UI: Koin 4, SessionRepository, Paging 3, Navigation 3, Material 3 + MaterialKolor + Coil 3)"]
    AND["androidApp (Android Entry)"]
    DSK["desktopApp (Nucleus 3 Desktop Shell)"]
    IOS["iosApp (SwiftUI + SharedLogic.framework)"]
    WEB["webApp (React 18 + Vite 7 + Kotlin/JS)"]

    API --> SL
    SL --> SH
    SH --> AND
    SH --> DSK
    SL --> IOS
    SL --> WEB
```

### Why `:sharedLogic` Is Separated from `:shared`

- **`:sharedLogic`** targets `android`, `jvm`, `iosArm64`, `iosSimulatorArm64`, and `js` with zero Compose, AndroidX Lifecycle, Paging 3, or Koin dependencies. `iosApp` consumes it as a static `SharedLogic.framework`, and `webApp` imports the generated ES module (`WanAndroidWebClient`) together with Kotlin/JS TypeScript declarations.
- **`:shared`** targets `android` and `jvm`, building on `api(projects.sharedLogic)` to provide the shared Compose Multiplatform Material 3 Expressive interface, Navigation 3 routes, Paging 3 `PagingSource` pipelines, Koin DI modules, and embedded `ComposeNativeWebview` reader.

For full architectural details, see [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

---

## Features

- **Content Feeds & Discovery**: Home feed with `BannerCarousel` and pinned (`top`) articles, Community Plaza, and categorized Open-Source Projects with thumbnail previews (Coil 3 on Android/Desktop, SwiftUI `AsyncImage` with fallback on iOS, responsive cards on Web).
- **Hot-Key Search & History**: Trending search keywords (`hotkey/json`), paginated keyword search, and persistent local search history (up to 12 recent queries with single-item removal and clear-all).
- **Account & Session Persistence**: Sign in, sign up, sign out, and automatic session restoration via `PersistentCookiesStorage` with `AuthExpiredException` (`errorCode == -1001`) detection across platforms.
- **Bookmarks (`Collect`)**: Optimistic collect/uncollect toggles across feeds, search results, and reader toolbars with automatic rollback on failure, plus a dedicated My Bookmarks view and external URL bookmarking (`lg/collect/add/json`).
- **Points (`Coins`) & Leaderboard**: Personal level/rank/points summary, global points leaderboard (`coin/rank`), and paginated personal point history (`lg/coin/list`).
- **Adaptive Design & Theming**: System / Light / Dark theme persistence, MaterialKolor `6.1.0` color palettes, Material 3 Adaptive single-to-dual-pane transitions, and desktop keyboard shortcuts (`⌘K` / `Ctrl+K`, `⌘1`–`⌘6`, `⌘\`, `⌘⇧F`, `⌘R` / `F5`).

---

## Repository Layout

```text
.
├── androidApp/          # Android application entry point (MainActivity, Application)
├── desktopApp/          # Nucleus 3 desktop shell, macOS native menu bar, packaging & GraalVM config
├── iosApp/              # Native SwiftUI iOS client consuming SharedLogic.framework
├── webApp/              # React 18 + TypeScript + Vite 7 client & nginx reverse-proxy template
├── shared/              # Shared Compose Multiplatform UI, ViewModels, Paging 3, Navigation 3, Koin DI
├── sharedLogic/         # UI-independent KMP networking, cookies, feed store, and native/JS bridges
├── docs/                # Architecture, API/pagination rules, and desktop shell documentation
├── gradle/              # Gradle wrapper (9.5.0) & version catalog (libs.versions.toml)
└── package.json         # Root npm workspace orchestrating Kotlin/JS library & webApp builds
```

---

## Getting Started

### Prerequisites

- **JDK 21** (the Gradle 9.5.0 wrapper is included; GraalVM 25 Community is auto-provisioned by Nucleus only when running native-image tasks)
- **Android SDK 37** (for `:androidApp` and Android library targets)
- **Node.js >= 22.12** (for `webApp` and root npm workspace scripts)
- **Xcode** with an **iOS 18.2+** SDK on macOS (for `iosApp`)

### Quick Run Commands

#### Android

```sh
./gradlew :androidApp:assembleDebug
```

#### Desktop (JVM)

```sh
# Run the desktop application on JDK 21
./gradlew :desktopApp:run

# Package a native installer for the current OS (DMG on macOS, NSIS on Windows, DEB on Linux)
./gradlew :desktopApp:packageDistributionForCurrentOS
```

See [docs/DESKTOP.md](docs/DESKTOP.md) for Compose Hot Reload, keyboard shortcuts, and GraalVM Native Image builds.

#### Web

```sh
# First-time setup: build the Kotlin/JS sharedLogic package and install npm workspace dependencies
npm run setup:web

# Start the Vite development server at http://127.0.0.1:8080 (proxies /api/ -> https://wanandroid.com)
npm start

# Production build (rebuilds sharedLogic JS bundle, runs tsc, and builds webApp/dist)
npm run build:web
npm run preview   # Serves preview at http://127.0.0.1:8081
```

> [!IMPORTANT]
> Production deployments must configure a same-origin `/api/` reverse proxy to `https://www.wanandroid.com/` with cookie domain/path rewriting because the upstream API does not expose browser CORS headers. See [webApp/README.md](webApp/README.md) and [webApp/deploy/nginx.conf](webApp/deploy/nginx.conf).

#### iOS

Open `iosApp/iosApp.xcodeproj` in Xcode and run the `iosApp` scheme on a simulator or device. The Xcode `Compile Kotlin Framework` build phase automatically invokes `:sharedLogic:embedAndSignAppleFrameworkForXcode`.

```sh
# Or build the simulator framework / unsigned Xcode project from the CLI
./gradlew :sharedLogic:linkDebugFrameworkIosSimulatorArm64
open iosApp/iosApp.xcodeproj
```

See [iosApp/README.md](iosApp/README.md) for headless `xcodebuild` commands and Android Studio build-phase notes.

---

## Verification & Testing

All shared tests run deterministically offline using Ktor `MockEngine` and controllable `ArticleService` test doubles:

```sh
# Shared business logic & Paging/ViewModel unit tests (JVM + Node.js)
./gradlew :sharedLogic:jvmTest :sharedLogic:jsNodeTest :shared:jvmTest

# iOS Simulator unit tests (macOS with simulator runtime installed)
./gradlew :sharedLogic:iosSimulatorArm64Test

# Android & Desktop compilation + Web TypeScript & production bundle check
./gradlew :androidApp:assembleDebug :desktopApp:compileKotlin
npm run build:web
```

---

## Documentation

- [Architecture Guide](docs/ARCHITECTURE.md) — Module boundaries, dual state-delivery model, cookie/session storage, and concurrency invariants.
- [API & Data Rules](docs/API_AND_DATA.md) — Complete WanAndroid endpoint mapping, 0-based vs. 1-based pagination rules, error recovery, and Web proxy contract.
- [Desktop Guide](docs/DESKTOP.md) — Nucleus 3 window shell, OS integrations, adaptive split-pane reader, shortcuts, and packaging/GraalVM builds.
- [iOS Guide](iosApp/README.md) — SwiftUI implementation, iOS 26 progressive enhancements, Xcode build phase, and `WanAndroidStore`.
- [Web Guide](webApp/README.md) — React + Kotlin/JS development, accessibility, and nginx deployment configuration.

---

## Acknowledgments

Powered by the [WanAndroid](https://www.wanandroid.com/) community and the [WanAndroid Open API](https://www.wanandroid.com/blog/show/2).
