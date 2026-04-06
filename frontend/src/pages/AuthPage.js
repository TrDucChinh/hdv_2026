import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { apiFetch, setSession } from '../api';

export default function AuthPage() {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const [loginUser, setLoginUser] = useState('');
  const [loginPass, setLoginPass] = useState('');

  const handleLogin = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError(null);
    try {
      const { res, data } = await apiFetch('/auth/login', {
        method: 'POST',
        body: JSON.stringify({ username: loginUser, password: loginPass }),
      });
      if (data?.code === 200 && data.result?.accessToken) {
        setSession({ accessToken: data.result.accessToken, username: loginUser });
        sessionStorage.setItem('examJoinPassword', loginPass);
        navigate('/exams');
      } else {
        setError(data?.message || `Đăng nhập thất bại (${res.status})`);
      }
    } catch (err) {
      setError(err.message || 'Không kết nối được máy chủ. Vui lòng thử lại.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="page narrow auth-page">
      <div className="panel auth-panel">
        <form onSubmit={handleLogin} className="stack-form">
          <h1 className="panel-title">Đăng nhập</h1>
          <p className="panel-sub">
            Tài khoản và mật khẩu do quản trị viên cấp. Nếu chưa có thông tin đăng nhập, vui lòng liên hệ bộ phận quản lý.
          </p>
          <label className="field">
            <span>Tên đăng nhập</span>
            <input value={loginUser} onChange={(e) => setLoginUser(e.target.value)} required autoComplete="username" />
          </label>
          <label className="field">
            <span>Mật khẩu</span>
            <input
              type="password"
              value={loginPass}
              onChange={(e) => setLoginPass(e.target.value)}
              required
              autoComplete="current-password"
            />
          </label>
          {error && <p className="form-error">{error}</p>}
          <button type="submit" className="btn btn-primary btn-block" disabled={loading}>
            {loading ? 'Đang xử lý…' : 'Đăng nhập'}
          </button>
        </form>
      </div>
    </div>
  );
}
