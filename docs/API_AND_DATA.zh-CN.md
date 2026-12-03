# 接口与数据规范

[English](API_AND_DATA.md) | **简体中文**

所有网络请求均封装在 `:sharedLogic` 模块中（`NetworkApi.kt`、`NetworkDataSource.kt`、`ArticleFeedPolicy.kt`），接口协议基于 [玩 Android 开放 API](https://www.wanandroid.com/blog/show/2)。

---

## 1. 基础地址与默认分页大小

- **原生与桌面端（`android`、`jvm`、`ios`）**：`https://wanandroid.com/`
- **Web 端（`js`）**：`/api/`（通过同源反向代理转发至 `https://www.wanandroid.com/` / `https://wanandroid.com`）
- **默认分页大小**：`NETWORK_PAGE_SIZE = 20`（支持分页大小参数的列表接口统一传递 `page_size=20`）

---

## 2. 接口映射总表

### 内容流与发现

| 功能 | 请求方法与路径 | 起始页 | 参数与说明 |
| --- | --- | --- | --- |
| 首页文章列表 | `GET article/list/{page}/json` | `0` | `page_size=20` |
| 首页置顶文章 | `GET article/top/json` | `—` | 仅在首页第 `0` 页置顶合并一次；刷新时若该接口失败会保留已有置顶 |
| 首页 Banner | `GET banner/json` | `—` | 用于 `BannerCarousel` 轮播展示 |
| 广场文章列表 | `GET user_article/list/{page}/json` | `0` | `page_size=20` |
| 项目分类树 | `GET project/tree/json` | `—` | 返回所有开源项目分类标签 |
| 分类项目列表 | `GET project/list/{page}/json` | `1` | `page_size=20`，`cid={categoryId}` |

### 搜索

| 功能 | 请求方法与路径 | 起始页 | 参数与说明 |
| --- | --- | --- | --- |
| 搜索热词 | `GET hotkey/json` | `—` | 热门关键字推荐 |
| 关键字搜索 | `POST article/query/{page}/json` | `0` | Query 参数 `page_size=20`，表单参数 `k={keyword}` |

### 用户认证与个人中心

| 功能 | 请求方法与路径 | 需要登录 | 参数与说明 |
| --- | --- | --- | --- |
| 用户登录 | `POST user/login` | 否 | 表单参数 `username`、`password`；响应写入认证 Cookie |
| 用户注册 | `POST user/register` | 否 | 表单参数 `username`、`password`、`repassword`；响应写入认证 Cookie |
| 退出登录 | `GET user/logout/json` | 可选 | `finally` 块保证必定清空本地 `PersistentCookiesStorage` |
| 个人信息 | `GET user/lg/userinfo/json` | 是 | 返回 `userInfo`、`coinInfo` 与 `collectArticleInfo` |

### 文章收藏（Collect）

| 功能 | 请求方法与路径 | 起始页 | 需要登录 | 参数与说明 |
| --- | --- | --- | --- | --- |
| 我的收藏列表 | `GET lg/collect/list/{page}/json` | `0` | 是 | `page_size=20` |
| 收藏站内文章 | `POST lg/collect/{id}/json` | `—` | 是 | 传入站内文章 ID |
| 收藏站外文章 | `POST lg/collect/add/json` | `—` | 是 | 表单参数 `title`、`author`、`link` |
| 取消收藏（信息流 / 阅读器） | `POST lg/uncollect_originId/{id}/json` | `—` | 是 | 按原始文章 ID 取消收藏 |
| 取消收藏（我的收藏页） | `POST lg/uncollect/{id}/json` | `—` | 是 | 表单参数 `originId`（缺省时传 `-1`） |

### 积分与排行（Coins）

| 功能 | 请求方法与路径 | 起始页 | 需要登录 | 参数与说明 |
| --- | --- | --- | --- | --- |
| 个人积分信息 | `GET lg/coin/userinfo/json` | `—` | 是 | 当前积分、等级与全站排名 |
| 全站积分排行榜 | `GET coin/rank/{page}/json` | `1` | 否 | 返回 `CoinRankPage` |
| 个人积分明细 | `GET lg/coin/list/{page}/json` | `1` | 是 | `page_size=20`，返回 `CoinRecordPage` |

---

## 3. 分页与异常处理规则

### 0-Based 与 1-Based 游标差异

玩 Android 不同接口的页码起点并不一致：

- **从 `0` 开始（`articleFirstPage`）**：`home`、`plaza`、`search`、`collect`
- **从 `1` 开始**：`projects`、`coinRank`、`coinHistory`

上述起始页规则集中定义在 `ArticleFeedPolicy.kt`、`FeedStore.kt` 及各 Paging 3 `PagingSource`（`ArticlePagingSource`、`SearchPagingSource`、`CollectPagingSource`、`CoinRankPagingSource`、`CoinHistoryPagingSource`）中，UI 层不自行硬编码页码规则。

### 末页判定逻辑

所有分页均使用服务端返回的 `over` 与 `pageCount` 字段判定是否还有下一页（`ArticleList.hasMorePages = !over && curPage < pageCount`），**绝不**使用 `datas.size < pageSize` 判断末页。原因在于服务端过滤（尤其是广场模块）可能导致某一页返回少于 20 条甚至空列表，但后续页仍有数据。当中间页为空且 `hasMorePages == true` 时，客户端会安全推进游标而不误判加载完成。

### 错误恢复与统一响应封装

- **响应封包（`Result<T>`）**：
  - `errorCode == 0`：请求成功，`requireData()` 返回非空 `data`。
  - `errorCode == -1001`（`ERROR_NOT_LOGGED_IN`）：抛出 `AuthExpiredException`，自动清理本地认证 Cookie 并重置为未登录状态。
  - 其他非零 `errorCode`：抛出异常并透传服务端 `errorMsg`（若为空则展示默认错误提示）。
- **状态保留与精确重试**：
  - 下拉刷新或追加分页失败时，列表始终保留已加载并展示的内容，不清空页面。
  - 分页追加失败后立即停止自动触底预加载，直到用户手动点击重试，且仅重试失败的同一页码，不会跳页。

---

## 4. Web 端同源反向代理与 Cookie 契约

由于玩 Android 上游接口未返回浏览器 CORS 跨域允许头，且登录 Cookie 默认绑定到 `wanandroid.com` 域名与 `/` 路径，因此纯静态文件托管无法在浏览器中直接请求接口或维持登录态。

本地 Vite 开发/预览配置（`webApp/vite.config.ts`）与参考部署配置（`webApp/deploy/nginx.conf`）共同遵循以下同源代理契约：

1. 将同源 `/api/*` 请求转发至 `https://www.wanandroid.com/*`，并启用 SNI 与上游 TLS 证书校验。
2. 将服务端响应头中的 `Set-Cookie` 域名（`wanandroid.com` / `www.wanandroid.com`）重写为当前 Web 站点域名。
3. 将 `Set-Cookie` 的 `Path` 从 `/` 重写为 `/api/`，使浏览器在访问 `/api/` 时自动携带会话 Cookie，同时避免污染站点其他路径。
