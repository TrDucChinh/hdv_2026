import React from 'react';
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import { clearSession, getAccessToken, getAuthUsername } from '../api';

export default function Layout() {
  const navigate = useNavigate();
  const loggedIn = !!getAccessToken();
  const displayName = getAuthUsername();

  const handleLogout = () => {
    clearSession();
    navigate('/');
  };

  return (
    <div className="app-shell">
      <header className="app-header-bar">
        <Link to="/" className="brand">
          <span className="brand-mark" aria-hidden />
          <span className="brand-text">QuizNow</span>
        </Link>
        <nav className="main-nav" aria-label="Chính">
          <NavLink to="/" end className={({ isActive }) => (isActive ? 'nav-link active' : 'nav-link')}>
            Trang chủ
          </NavLink>
          <NavLink to="/exams" className={({ isActive }) => (isActive ? 'nav-link active' : 'nav-link')}>
            Kỳ thi
          </NavLink>
          <NavLink to="/join-exam/3" className={({ isActive }) => (isActive ? 'nav-link active' : 'nav-link')}>
            Phòng thi
          </NavLink>
          {!loggedIn && (
            <NavLink to="/auth" className={({ isActive }) => (isActive ? 'nav-link active' : 'nav-link')}>
              Đăng nhập
            </NavLink>
          )}
        </nav>
        <div className="header-actions">
          {loggedIn && displayName && (
            <span className="user-pill" title={displayName}>
              {displayName}
            </span>
          )}
          {loggedIn && (
            <button type="button" className="btn btn-ghost btn-sm" onClick={handleLogout}>
              Đăng xuất
            </button>
          )}
        </div>
      </header>
      <main className="app-main">
        <Outlet />
      </main>
      <footer className="app-footer">
        <p>Hệ thống thi trắc nghiệm trực tuyến</p>
      </footer>
    </div>
  );
}
