import { Icon } from './components';
import type { CoinInfo, Section, UserInfo } from './types';

export function ProfilePage({
  user,
  coinInfo,
  collectedCount,
  onNavigate,
  onOpenAuth,
  onLogout,
}: {
  user: UserInfo | null;
  coinInfo: CoinInfo | null;
  collectedCount: number;
  onNavigate: (section: Section) => void;
  onOpenAuth: () => void;
  onLogout: () => void;
}) {
  const displayName = user ? (user.nickname?.trim() || user.username) : '';

  return (
    <div className="profile-page">
      <section className="profile-hero">
        {user ? (
          <>
            <div className="profile-identity">
              <div className="profile-avatar" aria-hidden="true">
                {Array.from(displayName)[0]?.toUpperCase() || 'U'}
              </div>
              <div className="profile-info">
                <div className="profile-name-row">
                  <h2>{displayName}</h2>
                  {coinInfo && <span className="level-badge">Lv.{coinInfo.level}</span>}
                </div>
                <p>@{user.username} · ID {user.id}</p>
              </div>
            </div>
            <div className="profile-stats">
              <button type="button" className="stat-box" onClick={() => onNavigate('rank')}>
                <strong>{coinInfo?.coinCount ?? user.coinCount}</strong>
                <span>总积分</span>
              </button>
              <button type="button" className="stat-box" onClick={() => onNavigate('rank')}>
                <strong>{coinInfo?.rank?.trim() ? `第 ${coinInfo.rank} 名` : '--'}</strong>
                <span>全站排名</span>
              </button>
              <button type="button" className="stat-box" onClick={() => onNavigate('collect')}>
                <strong>{collectedCount}</strong>
                <span>已收藏</span>
              </button>
            </div>
          </>
        ) : (
          <div className="profile-guest">
            <div>
              <span className="settings-hero-badge">个人空间</span>
              <h2>登录玩 Android 账号</h2>
              <p>同步云端收藏夹、查看个人积分成长等级与全站排名。</p>
            </div>
            <button type="button" className="primary-button" onClick={onOpenAuth}>
              立即登录 / 注册
            </button>
          </div>
        )}
      </section>

      <section className="profile-menu" aria-label="我的功能">
        <a href="#collect" className="profile-menu-item">
          <span className="menu-icon menu-icon-heart"><Icon name="heartFilled" /></span>
          <span className="menu-copy">
            <strong>我的收藏</strong>
            <small>{user ? `共 ${collectedCount} 篇收藏文章` : '登录后管理文章与站外链接'}</small>
          </span>
          <Icon name="chevronRight" />
        </a>
        <a href="#rank" className="profile-menu-item">
          <span className="menu-icon menu-icon-gold"><Icon name="trophy" /></span>
          <span className="menu-copy">
            <strong>积分排行榜</strong>
            <small>查看全站开发者积分榜与个人明细</small>
          </span>
          <Icon name="chevronRight" />
        </a>
        <a href="#settings" className="profile-menu-item">
          <span className="menu-icon menu-icon-accent"><Icon name="settings" /></span>
          <span className="menu-copy">
            <strong>外观与设置</strong>
            <small>浅色 / 深色 / 跟随系统主题设置</small>
          </span>
          <Icon name="chevronRight" />
        </a>
      </section>

      {user && (
        <button
          type="button"
          className="logout-button"
          onClick={() => {
            if (window.confirm('确定要退出当前账号吗？')) {
              onLogout();
            }
          }}
        >
          <Icon name="logout" />
          <span>退出当前账号</span>
        </button>
      )}
    </div>
  );
}
