# API & Data Rules

**English** | [简体中文](API_AND_DATA.zh-CN.md)

All network communication lives in `:sharedLogic` (`NetworkApi.kt`, `NetworkDataSource.kt`, `ArticleFeedPolicy.kt`), targeting the [WanAndroid Open API](https://www.wanandroid.com/blog/show/2).

---

## 1. Base URL & Page Size

- **Native & JVM (`android`, `jvm`, `ios`)**: `https://wanandroid.com/`
- **Web (`js`)**: `/api/` (same-origin reverse proxy to `https://www.wanandroid.com/` / `https://wanandroid.com`)
- **Default Page Size**: `NETWORK_PAGE_SIZE = 20` (`page_size=20` passed on paginated article/search/collect/coin-history endpoints).

---

## 2. Endpoint Mapping

### Feeds & Discovery

| Feature | Method & Path | Start Page | Parameters / Notes |
| --- | --- | --- | --- |
| Home Articles | `GET article/list/{page}/json` | `0` | `page_size=20` |
| Pinned Home Articles | `GET article/top/json` | `—` | Prepended once on Home page `0`; preserved if top endpoint fails during refresh |
| Home Banners | `GET banner/json` | `—` | Displayed in `BannerCarousel` |
| Community Plaza | `GET user_article/list/{page}/json` | `0` | `page_size=20` |
| Project Categories | `GET project/tree/json` | `—` | Returns available open-source project tabs |
| Project List | `GET project/list/{page}/json` | `1` | `page_size=20`, `cid={categoryId}` |

### Search

| Feature | Method & Path | Start Page | Parameters / Notes |
| --- | --- | --- | --- |
| Hot Keywords | `GET hotkey/json` | `—` | Trending search suggestions |
| Keyword Search | `POST article/query/{page}/json` | `0` | Query param `page_size=20`, form param `k={keyword}` |

### Authentication & Profile

| Feature | Method & Path | Auth Required | Parameters / Notes |
| --- | --- | --- | --- |
| Sign In | `POST user/login` | No | Form params `username`, `password`; sets auth cookies |
| Sign Up | `POST user/register` | No | Form params `username`, `password`, `repassword`; sets auth cookies |
| Sign Out | `GET user/logout/json` | Optional | Always clears local `PersistentCookiesStorage` in `finally` |
| User Profile | `GET user/lg/userinfo/json` | Yes | Returns `userInfo`, `coinInfo`, and `collectArticleInfo` |

### Bookmarks (`Collect`)

| Feature | Method & Path | Start Page | Auth Required | Parameters / Notes |
| --- | --- | --- | --- | --- |
| My Bookmarks | `GET lg/collect/list/{page}/json` | `0` | Yes | `page_size=20` |
| Bookmark Article | `POST lg/collect/{id}/json` | `—` | Yes | In-site article ID |
| Bookmark External Link | `POST lg/collect/add/json` | `—` | Yes | Form params `title`, `author`, `link` |
| Unbookmark (Feed / Reader) | `POST lg/uncollect_originId/{id}/json` | `—` | Yes | Uncollects by original article ID |
| Unbookmark (My Bookmarks) | `POST lg/uncollect/{id}/json` | `—` | Yes | Form param `originId` (`-1` when absent) |

### Points (`Coins`)

| Feature | Method & Path | Start Page | Auth Required | Parameters / Notes |
| --- | --- | --- | --- | --- |
| Personal Coin Summary | `GET lg/coin/userinfo/json` | `—` | Yes | Points, level, and rank |
| Global Leaderboard | `GET coin/rank/{page}/json` | `1` | No | Returns `CoinRankPage` |
| Personal Coin History | `GET lg/coin/list/{page}/json` | `1` | Yes | `page_size=20`, returns `CoinRecordPage` |

---

## 3. Pagination & Error-Handling Rules

### 0-Based vs. 1-Based Cursors

WanAndroid mixes 0-based and 1-based page indices depending on the endpoint:

- **0-based (`articleFirstPage`)**: `home`, `plaza`, `search`, `collect`
- **1-based**: `projects`, `coinRank`, `coinHistory`

These starting cursors are centralized in `ArticleFeedPolicy.kt`, `FeedStore.kt`, and the Paging 3 `PagingSource` classes (`ArticlePagingSource`, `SearchPagingSource`, `CollectPagingSource`, `CoinRankPagingSource`, `CoinHistoryPagingSource`).

### End-of-List Detection

Pagination end detection uses the server's `over` and `pageCount` fields (`ArticleList.hasMorePages = !over && curPage < pageCount`), **never** `datas.size < pageSize`. Server-side filtering (especially in Community Plaza) can return fewer than 20 items—or even an empty page—while subsequent pages still exist. When an intermediate page is empty and `hasMorePages` is `true`, the client advances cleanly without prematurely terminating the feed.

### Error Recovery & Envelope Semantics

- **Response Envelope (`Result<T>`)**:
  - `errorCode == 0`: Request succeeded; `requireData()` returns non-null `data`.
  - `errorCode == -1001` (`ERROR_NOT_LOGGED_IN`): Throws `AuthExpiredException`, clears local auth cookies, and prompts/returns the user to an unauthenticated state.
  - Any other non-zero `errorCode`: Throws an error surfacing `errorMsg` (or fallback status message).
- **Failure Preservation**:
  - Refresh or append failures keep previously loaded items visible on screen.
  - Failed append requests stop automatic infinite-scroll triggers until the user explicitly taps Retry, and retry the **exact failed page cursor** without skipping a page.

---

## 4. Web Reverse-Proxy & Cookie Contract

The upstream WanAndroid API does not send browser CORS headers, and its session cookies are scoped to `wanandroid.com` on `/`. Static hosting alone therefore fails in browsers for both API reads and authenticated actions.

Both local Vite modes (`webApp/vite.config.ts`) and the reference nginx config (`webApp/deploy/nginx.conf`) solve this by proxying `/api/` on the same origin:

1. Forward `/api/*` to `https://www.wanandroid.com/*` with SNI and upstream TLS certificate verification enabled.
2. Rewrite `Set-Cookie` domains (`wanandroid.com` / `www.wanandroid.com`) to the web origin host.
3. Rewrite `Set-Cookie` paths from `/` to `/api/` so browser requests under `/api/` automatically carry session cookies while isolating them from unrelated paths.
