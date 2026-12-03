# WanAndroid Web

[English](README.md) | **简体中文**

Web 客户端基于 **React 18**、**TypeScript 5.8**、语义化 HTML/CSS 与 **Vite 7** 构建，消费 `:sharedLogic` 导出的 Kotlin/JS ES 模块（`@JsExport WanAndroidWebClient`）。页面不使用 Compose Canvas 或 Wasm 运行时，React 仅负责渲染 Kotlin/JS 发出的 JSON 状态快照。

---

## 功能与交互特性

- **完整 Hash 路由导航**：支持浏览器前进/后退与 URL 直达，覆盖 `#home`、`#plaza`、`#projects`、`#rank`、`#search`、`#collect`、`#profile` 与 `#settings` 共 8 个频道视图。
- **信息流与发现**：集成 `BannerCarousel` 轮播图、首页快捷入口、置顶文章强调卡片、社区广场、开源项目分类筛选与 `SkeletonGrid` 骨架屏加载态。
- **搜索、账号、收藏与积分**：提供 `AuthModal` 登录/注册弹窗、`SearchPage`（热词与持久化搜索历史）、`CollectPage`（我的收藏与站外链接收藏）、`CoinRankPage`（全站积分排行与个人积分明细）以及 `ProfilePage` 个人中心。
- **滚动加载与刷新**：使用原生 `IntersectionObserver` 在列表接近底部时自动加载下一页（不支持该 API 的旧版浏览器会降级展示“加载更多”按钮）；失败时保留已展示文章并暂停自动加载，等待用户主动重试。页面保留浏览器原生纵向弹性滚动以支持移动端下拉刷新，未自行劫持触摸手势。
- **主题、存储与安全**：`WanAndroidWebClient` 通过 `window.localStorage` 持久化登录 Cookie 与搜索历史（受限环境自动降级为内存存储）；外观主题（跟随系统 / 浅色 / 深色）保存在 `wanandroid.theme`。外部文章链接仅允许 `http(s)` 协议并在新标签页通过 `noopener noreferrer` 打开，接口文本在 Kotlin 层完成 HTML 清理后再渲染。
- **无障碍支持**：具备语义化地标区域、跳过导航直达正文链接、`aria-live` 加载状态播报、清晰键盘焦点样式以及 `prefers-reduced-motion` 减弱动态效果适配。

---

## 本地开发

需要 **JDK 21** 与 **Node.js >= 22.12.0**。请务必在**仓库根目录**执行所有 npm 命令（以便 npm workspace 直接解析 `sharedLogic/build/dist/js/productionLibrary`）：

```sh
# 1. 编译 Kotlin/JS sharedLogic 库并安装 workspace 依赖
npm run setup:web

# 2. 启动 Vite 开发服务器（http://127.0.0.1:8080）
npm start
```

常用开发与构建脚本（均在仓库根目录执行）：

```sh
# 针对 Kotlin/JS 生成的 .d.ts 类型定义执行 TypeScript 类型检查
npm run typecheck --workspace webApp

# 重新编译 sharedLogic JS 产物、校验类型并打包生产静态资源至 webApp/dist/
npm run build:web

# 预览生产构建产物（http://127.0.0.1:8081）
npm run preview
```

> [!TIP]
> 每当修改 `sharedLogic` 中的 Kotlin 代码后，请重新执行 `:sharedLogic:jsBrowserProductionLibraryDistribution`（或直接运行 `npm run build:web`）；若 Vite 依赖缓存未刷新，请重启开发服务器。

---

## 生产环境部署

请将 `webApp/dist/` 部署在配置了**同源 `/api/` 反向代理**的 Web 服务器之后，转发至 `https://www.wanandroid.com/`。由于上游接口未提供浏览器 CORS 跨域头且依赖 Cookie 会话，仅托管静态文件无法完成接口访问与登录态维持。

本地 Vite 模式（`vite.config.ts`）与参考配置 [deploy/nginx.conf](deploy/nginx.conf) 均实现以下转发策略：

1. 将 `/api/` 代理至 `https://www.wanandroid.com/`，并启用上游 TLS 证书校验（`proxy_ssl_verify on`）。
2. 将响应中的 `Set-Cookie` 域名（`wanandroid.com` / `www.wanandroid.com`）重写为当前公网域名（`$host`）。
3. 将 `Set-Cookie` 的路径从 `/` 重写为 `/api/`。

请根据实际环境调整 [deploy/nginx.conf](deploy/nginx.conf) 中的 `server_name`、`root`、HTTPS 证书终止配置以及 `proxy_ssl_trusted_certificate` CA 路径，切勿将代理开放为可转发任意用户指定主机。
