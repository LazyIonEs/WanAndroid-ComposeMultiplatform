import { useEffect, useState, type CSSProperties, type ReactNode } from 'react';
import type { Article, BannerItem } from './types';

export type IconName =
  | 'home'
  | 'plaza'
  | 'projects'
  | 'rank'
  | 'search'
  | 'collect'
  | 'profile'
  | 'settings'
  | 'arrow'
  | 'sun'
  | 'moon'
  | 'system'
  | 'book'
  | 'offline'
  | 'refresh'
  | 'chevronLeft'
  | 'chevronRight'
  | 'arrowUp'
  | 'pin'
  | 'heart'
  | 'heartFilled'
  | 'flame'
  | 'clock'
  | 'close'
  | 'plus'
  | 'trophy'
  | 'logout'
  | 'eye'
  | 'eyeOff'
  | 'check';

export function Icon({ name, className = '' }: { name: IconName; className?: string }) {
  const paths: Record<IconName, ReactNode> = {
    home: <path d="m3 10 9-7 9 7v10a1 1 0 0 1-1 1h-5v-7H9v7H4a1 1 0 0 1-1-1Z" />,
    plaza: <><path d="M21 11a8 8 0 0 1-8 8H6l-4 3V11a8 8 0 0 1 8-8h3a8 8 0 0 1 8 8Z" /><path d="M7 10h9M7 14h6" /></>,
    projects: <><rect x="3" y="4" width="18" height="17" rx="3" /><path d="M8 2v4M16 2v4m-7 6-3 2 3 2m6-4 3 2-3 2" /></>,
    rank: <><path d="M6 9H4.5a2.5 2.5 0 0 1 0-5H6" /><path d="M18 9h1.5a2.5 2.5 0 0 0 0-5H18" /><path d="M4 22h16" /><path d="M10 14.66V17c0 .55-.47.98-.97 1.21C7.85 18.75 7 20.24 7 22" /><path d="M14 14.66V17c0 .55.47.98.97 1.21C16.15 18.75 17 20.24 17 22" /><path d="M18 2H6v7a6 6 0 0 0 12 0V2Z" /></>,
    trophy: <><path d="M6 9H4.5a2.5 2.5 0 0 1 0-5H6" /><path d="M18 9h1.5a2.5 2.5 0 0 0 0-5H18" /><path d="M4 22h16" /><path d="M10 14.66V17c0 .55-.47.98-.97 1.21C7.85 18.75 7 20.24 7 22" /><path d="M14 14.66V17c0 .55.47.98.97 1.21C16.15 18.75 17 20.24 17 22" /><path d="M18 2H6v7a6 6 0 0 0 12 0V2Z" /></>,
    search: <><circle cx="11" cy="11" r="7" /><path d="m21 21-4.35-4.35" /></>,
    collect: <path d="M19 14c1.49-1.46 3-3.21 3-5.5A5.5 5.5 0 0 0 16.5 3c-1.76 0-3 .5-4.5 2-1.5-1.5-2.74-2-4.5-2A5.5 5.5 0 0 0 2 8.5c0 2.3 1.5 4.05 3 5.5l7 7Z" />,
    heart: <path d="M19 14c1.49-1.46 3-3.21 3-5.5A5.5 5.5 0 0 0 16.5 3c-1.76 0-3 .5-4.5 2-1.5-1.5-2.74-2-4.5-2A5.5 5.5 0 0 0 2 8.5c0 2.3 1.5 4.05 3 5.5l7 7Z" />,
    heartFilled: <path fill="currentColor" d="M19 14c1.49-1.46 3-3.21 3-5.5A5.5 5.5 0 0 0 16.5 3c-1.76 0-3 .5-4.5 2-1.5-1.5-2.74-2-4.5-2A5.5 5.5 0 0 0 2 8.5c0 2.3 1.5 4.05 3 5.5l7 7Z" />,
    profile: <><circle cx="12" cy="8" r="4" /><path d="M20 21a8 8 0 0 0-16 0" /></>,
    settings: <><path d="m9.2 3-.7 2-2.1.6-2-.4-2 3.4 1.4 1.6.1 2.2-1.4 1.6 2 3.4 2.1-.4 1.9 1.1.7 2h4l.7-2 1.9-1.1 2.1.4 2-3.4-1.4-1.6.1-2.2 1.4-1.6-2-3.4-2 .4-2.1-.6-.7-2Z" /><circle cx="11.2" cy="11.5" r="3" /></>,
    arrow: <path d="M6 18 18 6M6 6h12v12" />,
    sun: <><circle cx="12" cy="12" r="4" /><path d="M12 2v2m0 16v2M2 12h2m16 0h2M5 5l1.5 1.5m11 11L19 19M5 19l1.5-1.5m11-11L19 5" /></>,
    moon: <path d="M20.5 14A8.5 8.5 0 0 1 10 3.5 9 9 0 1 0 20.5 14Z" />,
    system: <><rect x="2" y="3" width="20" height="14" rx="2" /><path d="M8 21h8m-4-4v4" /></>,
    book: <path d="M12 5v16m0-16C9 2 4 3 2 4v15c3-1 7-1 10 2 3-3 7-3 10-2V4c-2-1-7-2-10 1Z" />,
    offline: <><path d="m3 3 18 18M2 8a16 16 0 0 1 3-2m4-1a16 16 0 0 1 13 3M5 12a11 11 0 0 1 4-2m5 0a11 11 0 0 1 5 2m-11 4a6 6 0 0 1 7-1" /><circle cx="12" cy="20" r=".7" /></>,
    refresh: <><path d="M21 12a9 9 0 1 1-2.64-6.36" /><path d="M21 3v6h-6" /></>,
    chevronLeft: <path d="m15 18-6-6 6-6" />,
    chevronRight: <path d="m9 18 6-6-6-6" />,
    arrowUp: <><path d="M12 19V5" /><path d="m5 12 7-7 7 7" /></>,
    pin: <><path d="m12 17 5-5-2-2 1-5-4 4-4-4 1 5-2 2 5 5Z" /><path d="M12 17v4" /></>,
    flame: <path d="M8.5 14.5A2.5 2.5 0 0 0 11 12c0-1.38-.5-2-1-3-1.072-2.143-.224-4.054 2-6 .5 2.5 2 4.9 4 6.5 2 1.6 3 3.5 3 5.5a7 7 0 1 1-14 0c0-1.153.433-2.294 1-3a2.5 2.5 0 0 0 2.5 2.5z" />,
    clock: <><circle cx="12" cy="12" r="9" /><path d="M12 7v5l3 2" /></>,
    close: <path d="M18 6 6 18M6 6l12 12" />,
    plus: <path d="M12 5v14M5 12h14" />,
    logout: <><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" /><polyline points="16 17 21 12 16 7" /><line x1="21" y1="12" x2="9" y2="12" /></>,
    eye: <><path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7Z" /><circle cx="12" cy="12" r="3" /></>,
    eyeOff: <><path d="M9.88 9.88a3 3 0 1 0 4.24 4.24" /><path d="M10.73 5.08A10.43 10.43 0 0 1 12 5c7 0 10 7 10 7a13.16 13.16 0 0 1-1.67 2.68" /><path d="M6.61 6.61A13.526 13.526 0 0 0 2 12s3 7 10 7a9.74 9.74 0 0 0 5.39-1.61" /><line x1="2" y1="2" x2="22" y2="22" /></>,
    check: <polyline points="20 6 9 17 4 12" />,
  };
  return <svg className={`icon ${className}`} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.75" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">{paths[name]}</svg>;
}

export function safeWebUrl(value: string | null | undefined): string | undefined {
  if (!value?.trim()) return undefined;
  try {
    const url = new URL(value, 'https://wanandroid.com');
    return url.protocol === 'https:' || url.protocol === 'http:' ? url.href : undefined;
  } catch { return undefined; }
}

export function getCollectArticleId(article: Article): number | null {
  if (typeof article.originId === 'number' && article.originId > 0) return article.originId;
  if (typeof article.id === 'number' && article.id > 0) return article.id;
  return null;
}

function renderHighlightedTitle(title: string, query?: string): ReactNode {
  const tokens = query?.trim().split(/\s+/).filter(Boolean) ?? [];
  if (tokens.length === 0) return title;
  const escaped = tokens.map((t) => t.replace(/[.*+?^${}()|[\]\\]/g, '\\$&'));
  const regex = new RegExp(`(${escaped.join('|')})`, 'gi');
  const parts = title.split(regex);
  if (parts.length <= 1) return title;
  const lowerTokens = new Set(tokens.map((t) => t.toLowerCase()));
  return parts.map((part, i) =>
    lowerTokens.has(part.toLowerCase())
      ? <mark key={i} className="search-highlight">{part}</mark>
      : part
  );
}

export function BannerCarousel({ banners }: { banners: BannerItem[] }) {
  const [index, setIndex] = useState(0);
  const [paused, setPaused] = useState(false);

  useEffect(() => {
    if (index >= banners.length) setIndex(0);
  }, [banners.length, index]);

  useEffect(() => {
    if (banners.length <= 1 || paused) return;
    if (typeof window !== 'undefined' && window.matchMedia?.('(prefers-reduced-motion: reduce)').matches) return;
    const timer = window.setInterval(() => {
      setIndex((current) => (current + 1) % banners.length);
    }, 5000);
    return () => window.clearInterval(timer);
  }, [banners.length, paused]);

  if (banners.length === 0) return null;

  const active = banners[index % banners.length];
  const link = safeWebUrl(active.url);
  const image = safeWebUrl(active.imagePath);

  const prev = () => setIndex((current) => (current - 1 + banners.length) % banners.length);
  const next = () => setIndex((current) => (current + 1) % banners.length);

  return (
    <section
      className="banner-carousel"
      aria-label="精选推荐轮播"
      onMouseEnter={() => setPaused(true)}
      onMouseLeave={() => setPaused(false)}
      onFocus={() => setPaused(true)}
      onBlur={() => setPaused(false)}
    >
      <div className="banner-stage">
        {image && <img src={image} alt={active.title} referrerPolicy="no-referrer" />}
        <div className="banner-scrim" aria-hidden="true" />
        <div className="banner-overlay">
          <span className="banner-pill">精选推荐</span>
          <h2>
            {link ? (
              <a className="banner-link" href={link} target="_blank" rel="noopener noreferrer">
                {active.title || '查看详情'}
                <span className="sr-only">（在新标签页打开）</span>
              </a>
            ) : (active.title || '查看详情')}
          </h2>
        </div>

        {banners.length > 1 && (
          <>
            <button type="button" className="banner-nav banner-prev" onClick={prev} aria-label="上一张推荐">
              <Icon name="chevronLeft" />
            </button>
            <button type="button" className="banner-nav banner-next" onClick={next} aria-label="下一张推荐">
              <Icon name="chevronRight" />
            </button>
            <div className="banner-dots" role="tablist" aria-label="轮播页码">
              {banners.map((item, idx) => (
                <button
                  key={item.id}
                  type="button"
                  role="tab"
                  aria-selected={idx === index}
                  aria-label={`第 ${idx + 1} 张：${item.title}`}
                  className={`banner-dot ${idx === index ? 'active' : ''}`}
                  onClick={() => setIndex(idx)}
                />
              ))}
            </div>
          </>
        )}
      </div>
    </section>
  );
}

export function ArticleCard({
  article,
  project,
  featured,
  collected = false,
  highlightQuery,
  onToggleCollect,
}: {
  article: Article;
  project: boolean;
  featured: boolean;
  collected?: boolean;
  highlightQuery?: string;
  onToggleCollect?: (article: Article) => void;
}) {
  const author = article.author?.trim() || article.shareUser?.trim() || '社区分享';
  const date = article.niceDate?.trim() || article.niceShareDate?.trim();
  const link = safeWebUrl(article.link);
  const cover = safeWebUrl(article.envelopePic);
  const [imageFailed, setImageFailed] = useState(false);
  const hue = Array.from(author).reduce((total, char) => total + (char.codePointAt(0) ?? 0), 0) % 360;
  const canCollect = Boolean(onToggleCollect && getCollectArticleId(article) !== null);

  const chapterParts = [article.superChapterName?.trim(), article.chapterName?.trim()]
    .filter((value): value is string => Boolean(value));
  const chapterLabel = chapterParts.length > 1 && chapterParts[0] !== chapterParts[1]
    ? `${chapterParts[0]} · ${chapterParts[1]}`
    : (chapterParts[0] || (project ? '开源项目' : '技术分享'));

  return (
    <li className={`article-card ${project ? 'project-card' : ''} ${featured ? 'article-card-featured' : ''}`}>
      {project && (
        cover && !imageFailed ? (
          <div className="project-cover">
            <img src={cover} alt="" loading="lazy" referrerPolicy="no-referrer" onError={() => setImageFailed(true)} />
          </div>
        ) : (
          <div className="project-cover project-cover-fallback" aria-hidden="true">
            <Icon name="projects" />
          </div>
        )
      )}
      <article className="article-content">
        <div className="article-tags">
          {article.pinned && (
            <span className="tag tag-pinned">
              <Icon name="pin" />
              置顶
            </span>
          )}
          {article.fresh && <span className="tag tag-fresh">新</span>}
          <span className="tag">{chapterLabel}</span>
          {article.tags?.slice(0, 2).map((tag, idx) => (
            tag.name?.trim() ? <span key={`${tag.name}-${idx}`} className="tag tag-accent">{tag.name.trim()}</span> : null
          ))}
        </div>
        <h2>
          {link ? (
            <a className="article-link" href={link} target="_blank" rel="noopener noreferrer">
              {renderHighlightedTitle(article.title, highlightQuery)}
              <span className="sr-only">（在新标签页打开）</span>
            </a>
          ) : renderHighlightedTitle(article.title, highlightQuery)}
        </h2>
        {article.desc?.trim() && <p className="article-description">{article.desc}</p>}
        <div className="article-meta">
          <span className="author">
            <span className="avatar" style={{ '--avatar-hue': hue } as CSSProperties} aria-hidden="true">
              {Array.from(author)[0]}
            </span>
            <span className="author-name">{author}</span>
          </span>
          {date && <span className="article-date">{date}</span>}
          {canCollect ? (
            <button
              type="button"
              className={`collect-heart-btn ${collected ? 'collected' : ''}`}
              onClick={() => onToggleCollect?.(article)}
              aria-pressed={collected}
              aria-label={collected ? '取消收藏' : '收藏文章'}
              title={collected ? '取消收藏' : '收藏文章'}
            >
              <Icon name={collected ? 'heartFilled' : 'heart'} />
            </button>
          ) : (
            link && <Icon name="arrow" className="article-arrow" />
          )}
        </div>
      </article>
    </li>
  );
}

export function ErrorNotice({ children, retry, label = '重新加载' }: { children: ReactNode; retry: () => void; label?: string }) {
  return <div className="error-notice" role="alert"><p>{children}</p><button className="text-button" onClick={retry}>{label}</button></div>;
}

export function Placeholder({
  kind,
  title,
  message,
  retry,
  actionLabel,
}: {
  kind: 'loading' | 'empty' | 'error';
  title: string;
  message?: string;
  retry?: () => void;
  actionLabel?: string;
}) {
  return (
    <div className={`placeholder placeholder-${kind}`} role={kind === 'error' ? 'alert' : 'status'}>
      <div className="placeholder-icon" aria-hidden="true">
        {kind === 'loading' ? <span className="loader" /> : <Icon name={kind === 'error' ? 'offline' : 'book'} />}
      </div>
      <h2>{title}</h2>
      {message && <p>{message}</p>}
      {retry && (
        <button className="primary-button" onClick={retry}>
          {actionLabel ?? (kind === 'error' ? '重试' : '重新加载')}
        </button>
      )}
    </div>
  );
}

export function SkeletonGrid({ project }: { project: boolean }) {
  return (
    <ul className={`article-grid ${project ? 'project-grid' : ''}`} aria-hidden="true">
      {Array.from({ length: 6 }).map((_, idx) => (
        <li key={idx} className="skeleton-card">
          {project && <div className="skeleton-block skeleton-cover" />}
          <div className="skeleton-body">
            <div className="skeleton-block skeleton-tag" />
            <div className="skeleton-block skeleton-title" />
            <div className="skeleton-block skeleton-title short" />
            <div className="skeleton-footer">
              <div className="skeleton-block skeleton-avatar" />
              <div className="skeleton-block skeleton-meta" />
            </div>
          </div>
        </li>
      ))}
    </ul>
  );
}

export function FeedHeader({
  eyebrow,
  title,
  count,
  refreshing,
  onRefresh,
  extra,
}: {
  eyebrow: string;
  title: string;
  count?: number;
  refreshing?: boolean;
  onRefresh?: () => void;
  extra?: ReactNode;
}) {
  return (
    <div className="feed-header">
      <div>
        <p className="feed-eyebrow">{eyebrow}</p>
        <h2 className="feed-title">{title}</h2>
      </div>
      <div className="feed-header-actions">
        {extra}
        {typeof count === 'number' && count > 0 && <span className="count-pill">已载入 {count} 篇</span>}
        {onRefresh && (
          <button
            type="button"
            className={`icon-action-button ${refreshing ? 'spinning' : ''}`}
            onClick={onRefresh}
            disabled={refreshing}
            aria-label="刷新列表"
            title="刷新列表"
          >
            <Icon name="refresh" />
          </button>
        )}
      </div>
    </div>
  );
}
