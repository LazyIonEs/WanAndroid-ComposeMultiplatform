import { useEffect, useMemo, useRef, useState } from 'react';
import { AuthModal } from './AuthModal';
import { CoinRankPage } from './CoinRankPage';
import { CollectPage } from './CollectPage';
import {
  ArticleCard,
  BannerCarousel,
  ErrorNotice,
  FeedHeader,
  getCollectArticleId,
  Icon,
  Placeholder,
  SkeletonGrid,
  type IconName,
} from './components';
import { ProfilePage } from './ProfilePage';
import { SearchPage } from './SearchPage';
import type { Article, FeedSection, FeedState, Section } from './types';
import { useWanAndroid } from './useWanAndroid';

const primaryNav: FeedSection | 'rank' extends infer T ? T[] : never = ['home', 'plaza', 'projects', 'rank'];
const allSections: Section[] = ['home', 'plaza', 'projects', 'rank', 'search', 'collect', 'profile', 'settings'];
const labels: Record<Section, string> = {
  home: '首页',
  plaza: '广场',
  projects: '项目',
  rank: '排行',
  search: '搜索',
  collect: '收藏',
  profile: '我的',
  settings: '设置',
};

function readSection(): Section {
  const value = window.location.hash.slice(1);
  return allSections.includes(value as Section) ? value as Section : 'home';
}

function navigateTo(section: Section) {
  window.location.hash = `#${section}`;
}

function Feed({
  feed,
  section,
  eyebrow,
  heading,
  collectedSet,
  isLoggedIn,
  refresh,
  loadMore,
  onToggleCollect,
}: {
  feed: FeedState;
  section: FeedSection;
  eyebrow: string;
  heading: string;
  collectedSet: Set<number>;
  isLoggedIn: boolean;
  refresh: () => void;
  loadMore: () => void;
  onToggleCollect: (article: Article) => void;
}) {
  const busy = feed.loading || feed.refreshing;
  const empty = feed.articles.length === 0;
  const sentinel = useRef<HTMLDivElement>(null);
  const loadNext = useRef(loadMore);
  loadNext.current = loadMore;
  const supportsObserver = typeof IntersectionObserver !== 'undefined';

  useEffect(() => {
    const target = sentinel.current;
    if (!target || !supportsObserver || !feed.loaded || busy || feed.loadingMore || !feed.hasMore || feed.error || feed.failedToLoadMore) return;
    let requested = false;
    const observer = new IntersectionObserver((entries) => {
      if (!requested && entries.some((entry) => entry.isIntersecting)) {
        requested = true;
        observer.disconnect();
        loadNext.current();
      }
    }, { rootMargin: '0px 0px 240px 0px' });
    observer.observe(target);
    return () => observer.disconnect();
  }, [supportsObserver, empty, busy, feed.loaded, feed.loadedPage, feed.loadingMore, feed.hasMore, feed.error, feed.failedToLoadMore, feed.articles.length]);

  return (
    <section aria-label={`${labels[section]}文章`} aria-busy={busy || feed.loadingMore}>
      <FeedHeader
        eyebrow={eyebrow}
        title={heading}
        count={feed.articles.length}
        refreshing={busy}
        onRefresh={refresh}
      />
      {!empty && feed.error && !feed.failedToLoadMore && <ErrorNotice retry={refresh}>{feed.error}</ErrorNotice>}
      {empty && (busy || feed.loadingMore || (!feed.error && (!feed.loaded || feed.hasMore))) ? (
        <SkeletonGrid project={section === 'projects'} />
      ) : empty && feed.error ? (
        <Placeholder kind="error" title="内容加载失败" message={feed.error} retry={feed.failedToLoadMore ? loadMore : refresh} />
      ) : empty ? (
        <Placeholder kind="empty" title={section === 'projects' ? '这个分类暂时还没有项目' : '这里暂时还没有内容'} message="稍后再来看看，也许会有新的发现。" retry={refresh} />
      ) : (
        <ul className={`article-grid ${section === 'projects' ? 'project-grid' : ''}`}>
          {feed.articles.map((article, index) => {
            const targetId = getCollectArticleId(article);
            const collected = (targetId !== null && collectedSet.has(targetId)) || (Boolean(article.collect) && isLoggedIn);
            return (
              <ArticleCard
                key={`${article.id ?? article.link}-${index}`}
                article={article}
                project={section === 'projects'}
                featured={section === 'home' && Boolean(article.pinned)}
                collected={collected}
                onToggleCollect={onToggleCollect}
              />
            );
          })}
        </ul>
      )}
      <div ref={sentinel} className={empty ? 'load-sentinel' : 'pagination'} aria-live="polite">
        {!empty && (feed.loadingMore ? <p className="feed-progress" role="status"><span className="loader" />正在加载更多…</p>
          : feed.failedToLoadMore ? <ErrorNotice retry={loadMore} label="重试加载更多">{feed.error || '更多内容加载失败，请重试。'}</ErrorNotice>
          : !feed.hasMore ? <p className="end-note">已经看完啦，休息一下吧。<span aria-hidden="true"> ✳</span></p>
          : !feed.error && !busy && supportsObserver ? <p className="end-note">继续向下浏览，发现更多内容</p> : null)}
        {!supportsObserver && feed.loaded && feed.hasMore && !busy && !feed.loadingMore && !feed.error && (
          <button className="load-button" onClick={loadMore}>加载更多</button>
        )}
      </div>
    </section>
  );
}

type Theme = 'system' | 'light' | 'dark';
function readTheme(): Theme {
  try {
    const theme = localStorage.getItem('wanandroid.theme');
    if (theme === 'light' || theme === 'dark') return theme;
  } catch { /* Storage can be unavailable in private browsing. */ }
  return 'system';
}

function resolveEffectiveTheme(theme: Theme): 'light' | 'dark' {
  if (theme === 'light' || theme === 'dark') return theme;
  if (typeof window !== 'undefined' && window.matchMedia?.('(prefers-color-scheme: dark)').matches) return 'dark';
  return 'light';
}

function Settings({ theme, setTheme }: { theme: Theme; setTheme: (theme: Theme) => void }) {
  const options: { value: Theme; title: string; text: string; icon: IconName }[] = [
    { value: 'system', title: '跟随系统', text: '随设备外观自动切换', icon: 'system' },
    { value: 'light', title: '浅色模式', text: '明亮、清爽的阅读空间', icon: 'sun' },
    { value: 'dark', title: '深色模式', text: '适合夜间的柔和色彩', icon: 'moon' },
  ];
  return (
    <div className="settings-content">
      <section className="settings-hero">
        <div className="settings-hero-badge">外观与体验</div>
        <h2>让阅读更合心意</h2>
        <p>选择舒适的色彩模式，留一点安静的时间给技术沉淀与灵感发现。</p>
      </section>

      <fieldset className="settings-card">
        <legend>外观主题</legend>
        <div className="theme-options">
          {options.map((option) => (
            <label key={option.value} className={`theme-option ${theme === option.value ? 'selected' : ''}`}>
              <input
                type="radio"
                name="theme"
                value={option.value}
                checked={theme === option.value}
                onChange={() => setTheme(option.value)}
              />
              <span className={`theme-swatch theme-swatch-${option.value}`} aria-hidden="true">
                <span className="swatch-bar" />
                <span className="swatch-dot" />
              </span>
              <span className="theme-option-copy">
                <strong>
                  <Icon name={option.icon} />
                  {option.title}
                </strong>
                <small>{option.text}</small>
              </span>
            </label>
          ))}
        </div>
      </fieldset>

      <section className="about-card">
        <div className="brand-mark" aria-hidden="true">W<span>.</span></div>
        <div>
          <h2>WanAndroid</h2>
          <p>发现、分享、实践。基于玩 Android 开放 API 构建的跨平台阅读空间。</p>
          <a href="https://wanandroid.com" target="_blank" rel="noopener noreferrer">
            访问玩 Android 官网 <Icon name="arrow" /><span className="sr-only">（在新标签页打开）</span>
          </a>
        </div>
      </section>
    </div>
  );
}

export function App() {
  const [section, setSection] = useState<Section>(readSection);
  const [theme, setTheme] = useState<Theme>(readTheme);
  const [showBackTop, setShowBackTop] = useState(false);
  const [showAuthModal, setShowAuthModal] = useState(false);

  const api = useWanAndroid(section);
  const { state, bridgeError } = api;

  const collectedSet = useMemo(() => new Set(state.collectedIds), [state.collectedIds]);

  useEffect(() => {
    const update = () => setSection(readSection());
    window.addEventListener('hashchange', update);
    return () => window.removeEventListener('hashchange', update);
  }, []);

  useEffect(() => {
    document.title = `${labels[section]} · WanAndroid`;
    window.scrollTo(0, 0);
  }, [section]);

  useEffect(() => {
    document.documentElement.dataset.theme = theme;
    try { localStorage.setItem('wanandroid.theme', theme); } catch { /* The theme still applies for this session. */ }
    const effective = resolveEffectiveTheme(theme);
    document.querySelector('meta[name="theme-color"]')?.setAttribute('content', effective === 'dark' ? '#101713' : '#f4f7f3');
  }, [theme]);

  useEffect(() => {
    const onScroll = () => setShowBackTop(window.scrollY > 420);
    window.addEventListener('scroll', onScroll, { passive: true });
    return () => window.removeEventListener('scroll', onScroll);
  }, []);

  useEffect(() => {
    if (!state.actionMessage) return;
    const timer = window.setTimeout(() => api.clearActionMessage(), 2400);
    return () => window.clearTimeout(timer);
  }, [state.actionMessage, api]);

  const toggleQuickTheme = () => {
    const current = resolveEffectiveTheme(theme);
    setTheme(current === 'dark' ? 'light' : 'dark');
  };

  const handleToggleCollect = (article: Article) => {
    const targetId = getCollectArticleId(article);
    if (targetId === null) return;
    if (!state.user) {
      setShowAuthModal(true);
      return;
    }
    api.toggleCollect(targetId);
  };

  const activeCategoryName = state.categories.find((c) => c.id === state.selectedProjectId)?.name || '项目列表';
  const effectiveTheme = resolveEffectiveTheme(theme);
  const userDisplayInitial = state.user
    ? (Array.from(state.user.nickname?.trim() || state.user.username)[0]?.toUpperCase() || 'U')
    : null;

  return (
    <>
      <a className="skip-link" href="#main-content" onClick={(event) => { event.preventDefault(); document.getElementById('main-content')?.focus(); }}>跳到主要内容</a>

      {state.actionMessage && (
        <div className="toast-banner" role="status" aria-live="polite">
          <Icon name="check" />
          <span>{state.actionMessage}</span>
        </div>
      )}

      <header className="site-header">
        <div className="header-inner">
          <a href="#home" className="brand" aria-label="WanAndroid 首页">
            <span className="brand-mark" aria-hidden="true">W<span>.</span></span>
            <span>WanAndroid<small>开发者的阅读空间</small></span>
          </a>
          <nav aria-label="主要导航">
            {primaryNav.map((item) => (
              <a
                key={item}
                href={`#${item}`}
                className={`nav-link ${section === item ? 'active' : ''}`}
                aria-current={section === item ? 'page' : undefined}
              >
                <Icon name={item} />
                <span>{labels[item]}</span>
              </a>
            ))}
          </nav>
          <div className="header-actions">
            <a
              className={`settings-link ${section === 'search' ? 'active' : ''}`}
              href="#search"
              aria-label="搜索"
              title="搜索文章与热词"
              aria-current={section === 'search' ? 'page' : undefined}
            >
              <Icon name="search" />
            </a>
            <a
              className={`settings-link ${section === 'collect' ? 'active' : ''}`}
              href="#collect"
              aria-label="我的收藏"
              title="我的收藏"
              aria-current={section === 'collect' ? 'page' : undefined}
            >
              <Icon name="collect" />
            </a>
            <a
              className={`settings-link ${section === 'profile' ? 'active' : ''} ${userDisplayInitial ? 'avatar-pill' : ''}`}
              href="#profile"
              aria-label="个人中心"
              title={state.user ? (state.user.nickname || state.user.username) : '登录 / 个人中心'}
              aria-current={section === 'profile' ? 'page' : undefined}
            >
              {userDisplayInitial ? <span>{userDisplayInitial}</span> : <Icon name="profile" />}
            </a>
            <button
              type="button"
              className="settings-link"
              onClick={toggleQuickTheme}
              aria-label={effectiveTheme === 'dark' ? '切换到浅色模式' : '切换到深色模式'}
              title={effectiveTheme === 'dark' ? '切换到浅色模式' : '切换到深色模式'}
            >
              <Icon name={effectiveTheme === 'dark' ? 'sun' : 'moon'} />
            </button>
            <a
              className={`settings-link ${section === 'settings' ? 'active' : ''}`}
              href="#settings"
              aria-label="设置"
              title="外观与设置"
              aria-current={section === 'settings' ? 'page' : undefined}
            >
              <Icon name="settings" />
            </a>
          </div>
        </div>
      </header>

      <main id="main-content" className="main-content" tabIndex={-1}>
        <h1 className="sr-only">{labels[section]}</h1>

        {bridgeError ? (
          <Placeholder kind="error" title="内容暂时无法显示" message={bridgeError} retry={() => window.location.reload()} />
        ) : section === 'settings' ? (
          <Settings theme={theme} setTheme={setTheme} />
        ) : section === 'search' ? (
          <SearchPage
            hotKeys={state.hotKeys}
            searchHistory={state.searchHistory}
            searchQuery={state.searchQuery}
            searchFeed={state.search}
            collectedSet={collectedSet}
            onSearch={api.search}
            onLoadMore={api.loadMoreSearch}
            onClearSearch={api.clearSearch}
            onRemoveHistory={api.removeSearchHistory}
            onClearHistory={api.clearSearchHistory}
            onToggleCollect={handleToggleCollect}
          />
        ) : section === 'profile' ? (
          <ProfilePage
            user={state.user}
            coinInfo={state.coinInfo}
            collectedCount={state.collectedIds.length}
            onNavigate={navigateTo}
            onOpenAuth={() => setShowAuthModal(true)}
            onLogout={api.logout}
          />
        ) : section === 'collect' ? (
          <CollectPage
            user={state.user}
            collections={state.collections}
            onRefresh={api.refreshCollections}
            onLoadMore={api.loadMoreCollections}
            onUncollectFromMine={api.uncollectFromMine}
            onCollectExternal={api.collectExternal}
            onOpenAuth={() => setShowAuthModal(true)}
          />
        ) : section === 'rank' ? (
          <CoinRankPage
            user={state.user}
            coinInfo={state.coinInfo}
            coinRank={state.coinRank}
            coinHistory={state.coinHistory}
            onRefreshRank={api.refreshCoinRank}
            onLoadMoreRank={api.loadMoreCoinRank}
            onRefreshHistory={api.refreshCoinHistory}
            onLoadMoreHistory={api.loadMoreCoinHistory}
            onOpenAuth={() => setShowAuthModal(true)}
          />
        ) : section === 'projects' && state.categories.length === 0 ? (
          state.categoriesError ? <Placeholder kind="error" title="项目分类加载失败" message={state.categoriesError} retry={() => api.refresh('projects')} />
            : state.categoriesLoading || !state.projects.loaded ? <SkeletonGrid project />
            : <Placeholder kind="empty" title="暂无项目分类" message="新的开源灵感还在路上，稍后再来看看吧。" retry={() => api.refresh('projects')} />
        ) : (
          <>
            {section === 'home' && state.banners && state.banners.length > 0 && (
              <BannerCarousel banners={state.banners} />
            )}
            {section === 'home' && (
              <div className="quick-actions-row" aria-label="快捷入口">
                <a href="#search" className="quick-chip"><Icon name="search" /><span>热词搜索</span></a>
                <a href="#collect" className="quick-chip quick-chip-heart"><Icon name="heartFilled" /><span>我的收藏</span></a>
                <a href="#rank" className="quick-chip quick-chip-gold"><Icon name="trophy" /><span>积分排行</span></a>
                <a href="#projects" className="quick-chip quick-chip-accent"><Icon name="projects" /><span>开源项目</span></a>
              </div>
            )}
            {section === 'projects' && (
              <section className="category-section" aria-label="项目分类" aria-busy={state.categoriesLoading}>
                <div className="category-header">
                  <span>探索开源方向</span>
                  <span className="count-pill">{state.categories.length} 个分类</span>
                </div>
                <div className="category-list">
                  {state.categories.map((category) => (
                    <button
                      key={category.id}
                      className={`category-button ${category.id === state.selectedProjectId ? 'selected' : ''}`}
                      aria-pressed={category.id === state.selectedProjectId}
                      onClick={() => api.selectProject(category.id)}
                    >
                      {category.name}
                    </button>
                  ))}
                </div>
              </section>
            )}
            <Feed
              key={`${section}-${section === 'projects' ? state.selectedProjectId : ''}`}
              feed={state[section]}
              section={section}
              eyebrow={section === 'plaza' ? '社区动态' : section === 'projects' ? '开源灵感库' : '每日阅读'}
              heading={section === 'plaza' ? '最新分享' : section === 'projects' ? activeCategoryName : '精选与新知'}
              collectedSet={collectedSet}
              isLoggedIn={Boolean(state.user)}
              refresh={() => api.refresh(section)}
              loadMore={() => api.loadMore(section)}
              onToggleCollect={handleToggleCollect}
            />
          </>
        )}
      </main>

      {showBackTop && (
        <button
          type="button"
          className="back-to-top"
          onClick={() => window.scrollTo({ top: 0, behavior: 'smooth' })}
          aria-label="回到顶部"
          title="回到顶部"
        >
          <Icon name="arrowUp" />
        </button>
      )}

      <AuthModal
        open={showAuthModal}
        user={state.user}
        loading={state.authLoading}
        error={state.authError}
        onClose={() => setShowAuthModal(false)}
        onLogin={api.login}
        onRegister={api.register}
        onClearError={api.clearAuthError}
      />

      <footer className="site-footer">
        <span>保持好奇，持续生长。</span>
        <a href="https://wanandroid.com" target="_blank" rel="noopener noreferrer">
          内容来自玩 Android <Icon name="arrow" /><span className="sr-only">（在新标签页打开）</span>
        </a>
      </footer>
    </>
  );
}
