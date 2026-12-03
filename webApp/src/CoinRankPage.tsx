import { useEffect, useRef, useState } from 'react';
import { ErrorNotice, FeedHeader, Icon, Placeholder } from './components';
import type { CoinHistoryState, CoinInfo, CoinRankState, UserInfo } from './types';

export function CoinRankPage({
  user,
  coinInfo,
  coinRank,
  coinHistory,
  onRefreshRank,
  onLoadMoreRank,
  onRefreshHistory,
  onLoadMoreHistory,
  onOpenAuth,
}: {
  user: UserInfo | null;
  coinInfo: CoinInfo | null;
  coinRank: CoinRankState;
  coinHistory: CoinHistoryState;
  onRefreshRank: () => void;
  onLoadMoreRank: () => void;
  onRefreshHistory: () => void;
  onLoadMoreHistory: () => void;
  onOpenAuth: () => void;
}) {
  const [tab, setTab] = useState<'rank' | 'history'>('rank');
  const sentinel = useRef<HTMLDivElement>(null);
  const supportsObserver = typeof IntersectionObserver !== 'undefined';

  useEffect(() => {
    if (tab === 'history' && user && !coinHistory.loaded && !coinHistory.loading) {
      onRefreshHistory();
    }
  }, [tab, user, coinHistory.loaded, coinHistory.loading, onRefreshHistory]);

  const activeState = tab === 'rank' ? coinRank : coinHistory;
  const activeBusy = activeState.loading || activeState.refreshing;
  const activeLoadMore = tab === 'rank' ? onLoadMoreRank : onLoadMoreHistory;
  const loadMoreRef = useRef(activeLoadMore);
  loadMoreRef.current = activeLoadMore;

  useEffect(() => {
    const target = sentinel.current;
    if (!target || !supportsObserver) return;
    if (tab === 'history' && !user) return;
    if (!activeState.loaded || activeBusy || activeState.loadingMore || !activeState.hasMore || activeState.error || activeState.failedToLoadMore) return;
    let requested = false;
    const observer = new IntersectionObserver((entries) => {
      if (!requested && entries.some((entry) => entry.isIntersecting)) {
        requested = true;
        observer.disconnect();
        loadMoreRef.current();
      }
    }, { rootMargin: '0px 0px 240px 0px' });
    observer.observe(target);
    return () => observer.disconnect();
  }, [tab, user, supportsObserver, activeState.loaded, activeState.loadedPage, activeState.loadingMore, activeState.hasMore, activeState.error, activeState.failedToLoadMore, activeBusy, activeState.items.length]);

  const topThree = coinRank.items.slice(0, 3);
  const restRanks = coinRank.items.length >= 3 ? coinRank.items.slice(3) : coinRank.items;

  return (
    <div className="coin-page">
      <div className="coin-header-bar">
        <FeedHeader
          eyebrow="社区成长"
          title={tab === 'rank' ? '积分排行榜' : '我的积分明细'}
          refreshing={activeBusy}
          onRefresh={tab === 'rank' ? onRefreshRank : (user ? onRefreshHistory : undefined)}
        />
        <div className="segmented-control coin-tabs" role="tablist" aria-label="积分视图切换">
          <button
            type="button"
            role="tab"
            aria-selected={tab === 'rank'}
            className={`segment-btn ${tab === 'rank' ? 'active' : ''}`}
            onClick={() => setTab('rank')}
          >
            全站排行
          </button>
          <button
            type="button"
            role="tab"
            aria-selected={tab === 'history'}
            className={`segment-btn ${tab === 'history' ? 'active' : ''}`}
            onClick={() => setTab('history')}
          >
            我的明细
          </button>
        </div>
      </div>

      {tab === 'rank' ? (
        <>
          {coinInfo && (
            <div className="my-rank-banner">
              <div className="my-rank-copy">
                <Icon name="trophy" />
                <div>
                  <strong>我的当前排名 · 第 {coinInfo.rank || '--'} 名</strong>
                  <span>Lv.{coinInfo.level} · 总积分 {coinInfo.coinCount}</span>
                </div>
              </div>
              <button type="button" className="load-button" onClick={() => setTab('history')}>
                查看明细
              </button>
            </div>
          )}

          {coinRank.items.length === 0 && (coinRank.loading || !coinRank.loaded) ? (
            <Placeholder kind="loading" title="正在加载排行榜…" />
          ) : coinRank.items.length === 0 ? (
            <Placeholder kind="error" title="排行榜加载失败" message={coinRank.error || '请稍后重试'} retry={onRefreshRank} />
          ) : (
            <>
              {topThree.length === 3 && (
                <div className="podium-grid" aria-label="前三甲">
                  {[
                    { info: topThree[1], place: 2, medal: 'silver' },
                    { info: topThree[0], place: 1, medal: 'gold' },
                    { info: topThree[2], place: 3, medal: 'bronze' },
                  ].map(({ info, place, medal }) => {
                    const name = info.nickname?.trim() || info.username;
                    return (
                      <div key={`${place}-${info.userId}`} className={`podium-card podium-${medal}`}>
                        <span className="podium-place">#{place}</span>
                        <Icon name="trophy" className="podium-icon" />
                        <strong className="podium-name">{name}</strong>
                        <span className="podium-coins">{info.coinCount}</span>
                        <small>Lv.{info.level}</small>
                      </div>
                    );
                  })}
                </div>
              )}

              <ul className="rank-list">
                {restRanks.map((info, idx) => {
                  const name = info.nickname?.trim() || info.username;
                  return (
                    <li key={`${info.userId}-${info.rank}-${idx}`} className="rank-row">
                      <span className="rank-number">{info.rank || idx + 4}</span>
                      <span className="rank-avatar" aria-hidden="true">{Array.from(name)[0]?.toUpperCase() || 'U'}</span>
                      <div className="rank-user">
                        <strong>{name}</strong>
                        <small>Lv.{info.level}</small>
                      </div>
                      <span className="rank-score">{info.coinCount} 积分</span>
                    </li>
                  );
                })}
              </ul>
            </>
          )}
        </>
      ) : !user ? (
        <Placeholder
          kind="empty"
          title="登录后查看积分明细"
          message="每日签到、分享好文章都能积累社区积分。"
          retry={onOpenAuth}
          actionLabel="立即登录"
        />
      ) : (
        <>
          {coinInfo && (
            <div className="my-rank-banner">
              <div className="my-rank-copy">
                <Icon name="trophy" />
                <div>
                  <strong>当前总积分 {coinInfo.coinCount}</strong>
                  <span>Lv.{coinInfo.level} · 全站第 {coinInfo.rank || '--'} 名</span>
                </div>
              </div>
            </div>
          )}

          {coinHistory.items.length === 0 && (coinHistory.loading || !coinHistory.loaded) ? (
            <Placeholder kind="loading" title="正在加载积分明细…" />
          ) : coinHistory.items.length === 0 ? (
            <Placeholder
              kind={coinHistory.error ? 'error' : 'empty'}
              title={coinHistory.error ? '明细加载失败' : '暂无积分记录'}
              message={coinHistory.error || '签到或参与社区互动即可获取积分。'}
              retry={coinHistory.error ? onRefreshHistory : undefined}
            />
          ) : (
            <ul className="rank-list">
              {coinHistory.items.map((record) => (
                <li key={record.id} className="rank-row">
                  <div className="rank-user">
                    <strong>{record.reason || '积分变动'}</strong>
                    {record.desc && <small>{record.desc}</small>}
                  </div>
                  <span className="coin-delta-badge">+{record.coinCount}</span>
                </li>
              ))}
            </ul>
          )}
        </>
      )}

      <div ref={sentinel} className="pagination" aria-live="polite">
        {(tab === 'rank' || user) && activeState.items.length > 0 && (
          activeState.loadingMore ? <p className="feed-progress" role="status"><span className="loader" />正在加载更多…</p>
            : activeState.failedToLoadMore ? <ErrorNotice retry={activeLoadMore} label="重试">{activeState.error || '加载失败'}</ErrorNotice>
            : !activeState.hasMore ? <p className="end-note">已展示全部记录 <span aria-hidden="true">✳</span></p>
            : null
        )}
        {!supportsObserver && activeState.loaded && activeState.hasMore && !activeBusy && !activeState.loadingMore && (
          <button className="load-button" onClick={activeLoadMore}>加载更多</button>
        )}
      </div>
    </div>
  );
}
