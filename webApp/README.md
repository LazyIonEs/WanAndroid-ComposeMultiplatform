# WanAndroid Web

**English** | [简体中文](README.zh-CN.md)

The Web client uses **React 18**, **TypeScript 5.8**, semantic HTML/CSS, and **Vite 7**, consuming the Kotlin/JS ES module exported by `:sharedLogic` (`@JsExport WanAndroidWebClient`). No Compose Canvas or Wasm runtime is used—React renders JSON state snapshots emitted by Kotlin/JS.

---

## Features & Behavior

- **Full Hash-Routed Navigation**: Supports browser back/forward navigation and direct deep links across `#home`, `#plaza`, `#projects`, `#rank`, `#search`, `#collect`, `#profile`, and `#settings`.
- **Feeds & Discovery**: `BannerCarousel`, quick-action chips, pinned home articles, Community Plaza, categorized Open-Source Projects, and `SkeletonGrid` loading states.
- **Search, Auth, Bookmarks & Points**: `AuthModal` (login/register), `SearchPage` (hot keywords + persistent search history), `CollectPage` (my bookmarks + external URL bookmarking), `CoinRankPage` (global leaderboard + personal point history), and `ProfilePage`.
- **Infinite Scroll & Refresh**: Native `IntersectionObserver` loads subsequent pages automatically (falling back to a **Load More** button in older browsers). Failures preserve existing items and pause automatic paging until retry. Vertical overscroll remains enabled for native mobile browser pull-to-refresh without custom drag hijacking.
- **Theme, Storage & Security**: `WanAndroidWebClient` persists session cookies and search history in `window.localStorage` (falling back to in-memory storage when unavailable); theme preference (`system` / `light` / `dark`) is saved under `wanandroid.theme`. External article links validate `http(s)` schemes and open with `noopener noreferrer`, while API text is sanitized in Kotlin before rendering.
- **Accessibility**: Semantic landmarks, skip-to-content link, `aria-live` status announcements, keyboard focus rings, and `prefers-reduced-motion` support.

---

## Local Development

Requires **JDK 21** and **Node.js >= 22.12.0**. Run all npm commands from the **repository root** (so the npm workspace resolves `sharedLogic/build/dist/js/productionLibrary` directly):

```sh
# 1. Build the Kotlin/JS library and install workspace dependencies
npm run setup:web

# 2. Start Vite dev server at http://127.0.0.1:8080
npm start
```

Additional commands from the repository root:

```sh
# Type-check TypeScript against generated Kotlin/JS .d.ts definitions
npm run typecheck --workspace webApp

# Rebuild sharedLogic JS bundle, type-check, and create production bundle in webApp/dist/
npm run build:web

# Preview the production bundle at http://127.0.0.1:8081
npm run preview
```

> [!TIP]
> Rebuild `:sharedLogic:jsBrowserProductionLibraryDistribution` (or run `npm run build:web`) whenever Kotlin code in `sharedLogic` changes; restart Vite if its dependency cache holds an older bundle.

---

## Production Deployment

Serve `webApp/dist/` behind a **same-origin `/api/` reverse proxy** to `https://www.wanandroid.com/`. Static file hosting alone cannot bypass the upstream API's CORS policy or manage session cookies across origins.

Both local Vite modes (`vite.config.ts`) and the reference [deploy/nginx.conf](deploy/nginx.conf) configuration:

1. Proxy `/api/` to `https://www.wanandroid.com/` with upstream TLS certificate verification (`proxy_ssl_verify on`).
2. Rewrite `Set-Cookie` domains (`wanandroid.com` / `www.wanandroid.com`) to the public host (`$host`).
3. Rewrite `Set-Cookie` path from `/` to `/api/`.

Adjust `server_name`, `root`, HTTPS termination, and `proxy_ssl_trusted_certificate` in [deploy/nginx.conf](deploy/nginx.conf) for your host environment. Never proxy arbitrary user-supplied hosts.
