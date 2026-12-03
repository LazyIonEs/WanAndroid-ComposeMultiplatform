import { useEffect, useRef, useState, type FormEvent } from 'react';
import { ArticleCard, ErrorNotice, FeedHeader, Icon, Placeholder, SkeletonGrid } from './components';
import type { Article, FeedState, UserInfo } from './types';

export function CollectPage({
  user,
  collections,
  onRefresh,
  onLoadMore,
  onUncollectFromMine,
  onCollectExternal,
  onOpenAuth,
}: {
  user: UserInfo | null;
  collections: FeedState;
  onRefresh: () => void;
  onLoadMore: () => void;
  onUncollectFromMine: (id: number, originId: number) => void;
  onCollectExternal: (title: string, author: string, link: string) => void;
  onOpenAuth: () => void;
}) {
  const [showAdd, setShowAdd] = useState(false);
  const [title, setTitle] = useState('');
  const [author, setAuthor] = useState('');
  const [link, setLink] = useState('');
  const [formError, setFormError] = useState<string | null>(null);

  const sentinel = useRef<HTMLDivElement>(null);
  const loadNext = useRef(onLoadMore);
  loadNext.current = onLoadMore;
  const supportsObserver = typeof IntersectionObserver !== 'undefined';

  const busy = collections.loading || collections.refreshing;
  const empty = collections.articles.length === 0;

  useEffect(() => {
    const target = sentinel.current;
    if (!user || !target || !supportsObserver || !collections.loaded || busy || collections.loadingMore || !collections.hasMore || collections.error || collections.failedToLoadMore) return;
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
  }, [user, supportsObserver, empty, busy, collections.loaded, collections.loadedPage, collections.loadingMore, collections.hasMore, collections.error, collections.failedToLoadMore, collections.articles.length]);

  if (!user) {
    return (
      <Placeholder
        kind="empty"
        title="登录后查看收藏文章"
        message="登录玩 Android 账号，随时保存和回顾你感兴趣的技术文章。"
        retry={onOpenAuth}
        actionLabel="立即登录"
      />
    );
  }

  const submitExternal = (event: FormEvent) => {
    event.preventDefault();
    const cleanTitle = title.trim();
    const cleanLink = link.trim();
    if (!cleanTitle) {
      setFormError('请输入文章标题');
      return;
    }
    if (!cleanLink.startsWith('http://') && !cleanLink.startsWith('https://')) {
      setFormError('请输入有效的 http/https 链接');
      return;
    }
    onCollectExternal(cleanTitle, author.trim(), cleanLink);
    setTitle('');
    setAuthor('');
    setLink('');
    setFormError(null);
    setShowAdd(false);
  };

  return (
    <section aria-label="我的收藏" aria-busy={busy || collections.loadingMore}>
      <FeedHeader
        eyebrow="我的空间"
        title="全部收藏"
        count={collections.articles.length}
        refreshing={busy}
        onRefresh={onRefresh}
        extra={
          <button type="button" className="add-collect-btn" onClick={() => setShowAdd(true)}>
            <Icon name="plus" />
            <span>收藏站外文章</span>
          </button>
        }
      />

      {!empty && collections.error && !collections.failedToLoadMore && (
        <ErrorNotice retry={onRefresh}>{collections.error}</ErrorNotice>
      )}

      {empty && (busy || !collections.loaded) ? (
        <SkeletonGrid project={false} />
      ) : empty && collections.error ? (
        <Placeholder kind="error" title="加载收藏失败" message={collections.error} retry={onRefresh} />
      ) : empty ? (
        <Placeholder kind="empty" title="还没有收藏文章" message="点击文章右下角爱心，或点击右上角“收藏站外文章”。" retry={onRefresh} />
      ) : (
        <ul className="article-grid">
          {collections.articles.map((article: Article, idx: number) => (
            <ArticleCard
              key={`${article.id ?? article.link}-${idx}`}
              article={article}
              project={false}
              featured={false}
              collected
              onToggleCollect={(item) => {
                if (typeof item.id === 'number') {
                  onUncollectFromMine(item.id, typeof item.originId === 'number' ? item.originId : -1);
                }
              }}
            />
          ))}
        </ul>
      )}

      <div ref={sentinel} className={empty ? 'load-sentinel' : 'pagination'} aria-live="polite">
        {!empty && (collections.loadingMore ? <p className="feed-progress" role="status"><span className="loader" />正在加载更多…</p>
          : collections.failedToLoadMore ? <ErrorNotice retry={onLoadMore} label="重试加载更多">{collections.error || '加载失败'}</ErrorNotice>
          : !collections.hasMore ? <p className="end-note">已加载全部收藏 <span aria-hidden="true">✳</span></p>
          : !collections.error && !busy && supportsObserver ? <p className="end-note">继续向下浏览，加载更多收藏</p> : null)}
        {!supportsObserver && collections.loaded && collections.hasMore && !busy && !collections.loadingMore && !collections.error && (
          <button className="load-button" onClick={onLoadMore}>加载更多</button>
        )}
      </div>

      {showAdd && (
        <div
          className="modal-backdrop"
          role="presentation"
          onClick={(e) => {
            if (e.target === e.currentTarget) setShowAdd(false);
          }}
        >
          <div className="modal-card" role="dialog" aria-modal="true" aria-labelledby="add-collect-title">
            <div className="modal-header">
              <div>
                <span className="modal-eyebrow">站外链接</span>
                <h2 id="add-collect-title">收藏站外文章</h2>
              </div>
              <button type="button" className="icon-action-button" onClick={() => setShowAdd(false)} aria-label="关闭弹窗">
                <Icon name="close" />
              </button>
            </div>
            <form className="auth-form" onSubmit={submitExternal}>
              <label className="form-field">
                <span>标题</span>
                <input
                  type="text"
                  placeholder="文章标题"
                  value={title}
                  onChange={(e) => { setTitle(e.target.value); setFormError(null); }}
                  autoFocus
                />
              </label>
              <label className="form-field">
                <span>作者（选填）</span>
                <input
                  type="text"
                  placeholder="作者昵称"
                  value={author}
                  onChange={(e) => setAuthor(e.target.value)}
                />
              </label>
              <label className="form-field">
                <span>文章链接</span>
                <input
                  type="url"
                  placeholder="https://..."
                  value={link}
                  onChange={(e) => { setLink(e.target.value); setFormError(null); }}
                />
              </label>
              {formError && <div className="error-notice modal-error" role="alert"><p>{formError}</p></div>}
              <button type="submit" className="primary-button submit-button">保存收藏</button>
            </form>
          </div>
        </div>
      )}
    </section>
  );
}
