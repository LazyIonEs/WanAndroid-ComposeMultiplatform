import { useEffect, useRef, useState, type FormEvent } from 'react';
import { ArticleCard, ErrorNotice, FeedHeader, Icon, Placeholder, SkeletonGrid } from './components';
import type { Article, FeedState, HotKey } from './types';

export function SearchPage({
  hotKeys,
  searchHistory,
  searchQuery,
  searchFeed,
  collectedSet,
  onSearch,
  onLoadMore,
  onClearSearch,
  onRemoveHistory,
  onClearHistory,
  onToggleCollect,
}: {
  hotKeys: HotKey[];
  searchHistory: string[];
  searchQuery: string;
  searchFeed: FeedState;
  collectedSet: Set<number>;
  onSearch: (keyword: string) => void;
  onLoadMore: () => void;
  onClearSearch: () => void;
  onRemoveHistory: (keyword: string) => void;
  onClearHistory: () => void;
  onToggleCollect: (article: Article) => void;
}) {
  const [input, setInput] = useState(searchQuery);
  const sentinel = useRef<HTMLDivElement>(null);
  const loadNext = useRef(onLoadMore);
  loadNext.current = onLoadMore;
  const supportsObserver = typeof IntersectionObserver !== 'undefined';

  useEffect(() => {
    setInput(searchQuery);
  }, [searchQuery]);

  const busy = searchFeed.loading || searchFeed.refreshing;
  const empty = searchFeed.articles.length === 0;
  const hasActiveQuery = searchQuery.trim().length > 0;

  useEffect(() => {
    const target = sentinel.current;
    if (!target || !supportsObserver || !hasActiveQuery || !searchFeed.loaded || busy || searchFeed.loadingMore || !searchFeed.hasMore || searchFeed.error || searchFeed.failedToLoadMore) return;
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
  }, [supportsObserver, hasActiveQuery, empty, busy, searchFeed.loaded, searchFeed.loadedPage, searchFeed.loadingMore, searchFeed.hasMore, searchFeed.error, searchFeed.failedToLoadMore, searchFeed.articles.length]);

  const handleSubmit = (event: FormEvent) => {
    event.preventDefault();
    const trimmed = input.trim();
    if (!trimmed) {
      onClearSearch();
      return;
    }
    onSearch(trimmed);
  };

  const triggerKeyword = (keyword: string) => {
    setInput(keyword);
    onSearch(keyword);
  };

  return (
    <div className="search-page">
      <form className="search-hero-bar" onSubmit={handleSubmit} role="search">
        <div className="search-input-box">
          <Icon name="search" className="search-leading-icon" />
          <input
            type="search"
            value={input}
            onChange={(e) => {
              const value = e.target.value;
              setInput(value);
              if (!value.trim() && hasActiveQuery) onClearSearch();
            }}
            placeholder="搜索文章、作者或关键字（空格分隔多个词）"
            aria-label="搜索关键词"
          />
          {input && (
            <button
              type="button"
              className="search-clear-btn"
              onClick={() => {
                setInput('');
                onClearSearch();
              }}
              aria-label="清除输入"
            >
              <Icon name="close" />
            </button>
          )}
        </div>
        <button type="submit" className="primary-button search-submit-btn">搜索</button>
      </form>

      {!hasActiveQuery ? (
        <div className="search-discovery">
          {hotKeys.length > 0 && (
            <section className="discovery-panel" aria-label="搜索热词">
              <div className="panel-heading">
                <h3>搜索热词</h3>
                <span className="count-pill">热门方向</span>
              </div>
              <div className="chip-cloud">
                {hotKeys.map((item, idx) => {
                  const isHot = idx < 3;
                  return (
                    <button
                      key={item.id}
                      type="button"
                      className={`hotkey-chip ${isHot ? 'hot' : ''}`}
                      onClick={() => triggerKeyword(item.name)}
                    >
                      {isHot && <Icon name="flame" />}
                      <span>{item.name}</span>
                    </button>
                  );
                })}
              </div>
            </section>
          )}

          {searchHistory.length > 0 && (
            <section className="discovery-panel" aria-label="最近搜索">
              <div className="panel-heading">
                <h3>最近搜索</h3>
                <button type="button" className="text-button" onClick={onClearHistory}>清空</button>
              </div>
              <div className="chip-cloud">
                {searchHistory.map((keyword) => (
                  <span key={keyword} className="history-chip">
                    <button type="button" className="history-chip-label" onClick={() => triggerKeyword(keyword)}>
                      <Icon name="clock" />
                      <span>{keyword}</span>
                    </button>
                    <button
                      type="button"
                      className="history-chip-remove"
                      onClick={() => onRemoveHistory(keyword)}
                      aria-label={`删除历史记录 ${keyword}`}
                    >
                      <Icon name="close" />
                    </button>
                  </span>
                ))}
              </div>
            </section>
          )}

          {hotKeys.length === 0 && searchHistory.length === 0 && (
            <Placeholder
              kind="empty"
              title="探索玩 Android 知识库"
              message="输入 Compose、Kotlin、面试等关键词，支持用空格组合多个词。"
            />
          )}
        </div>
      ) : (
        <section aria-label="搜索结果" aria-busy={busy || searchFeed.loadingMore}>
          <FeedHeader
            eyebrow="搜索结果"
            title={`“${searchQuery}”`}
            count={searchFeed.articles.length}
            refreshing={busy}
            onRefresh={() => onSearch(searchQuery)}
          />
          {empty && (busy || !searchFeed.loaded) ? (
            <SkeletonGrid project={false} />
          ) : empty && searchFeed.error ? (
            <Placeholder kind="error" title="搜索失败" message={searchFeed.error} retry={() => onSearch(searchQuery)} />
          ) : empty ? (
            <Placeholder kind="empty" title="未找到相关文章" message="换个关键词试试，或减少筛选条件。" />
          ) : (
            <ul className="article-grid">
              {searchFeed.articles.map((article, idx) => {
                const collected = typeof article.id === 'number' && collectedSet.has(article.id);
                return (
                  <ArticleCard
                    key={`${article.id ?? article.link}-${idx}`}
                    article={article}
                    project={false}
                    featured={false}
                    collected={collected}
                    highlightQuery={searchQuery}
                    onToggleCollect={onToggleCollect}
                  />
                );
              })}
            </ul>
          )}

          <div ref={sentinel} className={empty ? 'load-sentinel' : 'pagination'} aria-live="polite">
            {!empty && (searchFeed.loadingMore ? <p className="feed-progress" role="status"><span className="loader" />正在加载更多…</p>
              : searchFeed.failedToLoadMore ? <ErrorNotice retry={onLoadMore} label="重试加载更多">{searchFeed.error || '加载失败'}</ErrorNotice>
              : !searchFeed.hasMore ? <p className="end-note">已显示全部搜索结果 <span aria-hidden="true">✳</span></p>
              : !searchFeed.error && !busy && supportsObserver ? <p className="end-note">继续向下浏览，加载更多结果</p> : null)}
            {!supportsObserver && searchFeed.loaded && searchFeed.hasMore && !busy && !searchFeed.loadingMore && !searchFeed.error && (
              <button className="load-button" onClick={onLoadMore}>加载更多</button>
            )}
          </div>
        </section>
      )}
    </div>
  );
}
