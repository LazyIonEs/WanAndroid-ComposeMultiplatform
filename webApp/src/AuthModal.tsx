import { useEffect, useState, type FormEvent } from 'react';
import { Icon } from './components';
import type { UserInfo } from './types';

export function AuthModal({
  open,
  user,
  loading,
  error,
  onClose,
  onLogin,
  onRegister,
  onClearError,
}: {
  open: boolean;
  user: UserInfo | null;
  loading: boolean;
  error: string | null;
  onClose: () => void;
  onLogin: (username: string, password: string) => void;
  onRegister: (username: string, password: string, repassword: string) => void;
  onClearError: () => void;
}) {
  const [registerMode, setRegisterMode] = useState(false);
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [localError, setLocalError] = useState<string | null>(null);

  useEffect(() => {
    if (open && user) {
      onClose();
    }
  }, [open, user, onClose]);

  useEffect(() => {
    if (!open) return;
    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key === 'Escape' && !loading) onClose();
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [open, loading, onClose]);

  if (!open) return null;

  const switchMode = (isRegister: boolean) => {
    setRegisterMode(isRegister);
    setLocalError(null);
    onClearError();
  };

  const submit = (event: FormEvent) => {
    event.preventDefault();
    if (loading) return;
    setLocalError(null);
    onClearError();
    const cleanUser = username.trim();
    if (!cleanUser) {
      setLocalError('请输入用户名');
      return;
    }
    if (password.length < 6) {
      setLocalError('密码长度至少需要 6 位');
      return;
    }
    if (registerMode) {
      if (password !== confirmPassword) {
        setLocalError('两次输入的密码不一致');
        return;
      }
      onRegister(cleanUser, password, confirmPassword);
    } else {
      onLogin(cleanUser, password);
    }
  };

  const displayError = localError || error;

  return (
    <div
      className="modal-backdrop"
      role="presentation"
      onClick={(event) => {
        if (event.target === event.currentTarget && !loading) onClose();
      }}
    >
      <div className="modal-card" role="dialog" aria-modal="true" aria-labelledby="auth-modal-title">
        <div className="modal-header">
          <div>
            <span className="modal-eyebrow">WanAndroid 账号</span>
            <h2 id="auth-modal-title">{registerMode ? '注册新账号' : '欢迎回来'}</h2>
          </div>
          <button type="button" className="icon-action-button" onClick={onClose} disabled={loading} aria-label="关闭弹窗">
            <Icon name="close" />
          </button>
        </div>

        <p className="modal-subtitle">登录后即可同步文章收藏、查看个人积分与全站排行。</p>

        <div className="segmented-control" role="tablist" aria-label="登录或注册">
          <button
            type="button"
            role="tab"
            aria-selected={!registerMode}
            className={`segment-btn ${!registerMode ? 'active' : ''}`}
            onClick={() => switchMode(false)}
          >
            登录
          </button>
          <button
            type="button"
            role="tab"
            aria-selected={registerMode}
            className={`segment-btn ${registerMode ? 'active' : ''}`}
            onClick={() => switchMode(true)}
          >
            注册
          </button>
        </div>

        <form className="auth-form" onSubmit={submit}>
          <label className="form-field">
            <span>用户名</span>
            <input
              type="text"
              autoComplete="username"
              placeholder="请输入玩 Android 用户名"
              value={username}
              onChange={(e) => {
                setUsername(e.target.value);
                setLocalError(null);
              }}
              autoFocus
            />
          </label>

          <label className="form-field">
            <span>密码</span>
            <div className="password-input-wrap">
              <input
                type={showPassword ? 'text' : 'password'}
                autoComplete={registerMode ? 'new-password' : 'current-password'}
                placeholder="至少 6 位密码"
                value={password}
                onChange={(e) => {
                  setPassword(e.target.value);
                  setLocalError(null);
                }}
              />
              <button
                type="button"
                className="password-toggle"
                onClick={() => setShowPassword((prev) => !prev)}
                aria-label={showPassword ? '隐藏密码' : '显示密码'}
              >
                <Icon name={showPassword ? 'eyeOff' : 'eye'} />
              </button>
            </div>
          </label>

          {registerMode && (
            <label className="form-field">
              <span>确认密码</span>
              <input
                type={showPassword ? 'text' : 'password'}
                autoComplete="new-password"
                placeholder="请再次输入密码"
                value={confirmPassword}
                onChange={(e) => {
                  setConfirmPassword(e.target.value);
                  setLocalError(null);
                }}
              />
            </label>
          )}

          {displayError && (
            <div className="error-notice modal-error" role="alert">
              <p>{displayError}</p>
            </div>
          )}

          <button type="submit" className="primary-button submit-button" disabled={loading}>
            {loading && <span className="loader" />}
            {registerMode ? '注册并登录' : '立即登录'}
          </button>
        </form>
      </div>
    </div>
  );
}
