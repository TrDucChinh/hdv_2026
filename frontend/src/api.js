import { API_BASE } from './config';
import { mockApiFetch, mockJoinExamFetch } from './mock/apiMock';

const USE_MOCK = process.env.REACT_APP_MOCK_API === 'true';

export function getAccessToken() {
  return localStorage.getItem('accessToken');
}

export function setSession({ accessToken, username }) {
  if (accessToken) localStorage.setItem('accessToken', accessToken);
  if (username) localStorage.setItem('authUsername', username);
}

export function clearSession() {
  localStorage.removeItem('accessToken');
  localStorage.removeItem('authUsername');
  sessionStorage.removeItem('examJoinPassword');
}

export function getAuthUsername() {
  return localStorage.getItem('authUsername');
}

/**
 * Gọi API qua gateway. Tự gắn Bearer nếu đã đăng nhập (các route cần JWT).
 */
export async function apiFetch(path, options = {}) {
  const headers = {
    'Content-Type': 'application/json',
    ...options.headers,
  };
  const token = getAccessToken();
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  if (USE_MOCK) {
    return mockApiFetch(path, { ...options, headers });
  }

  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });
  let data = null;
  try {
    data = await res.json();
  } catch {
    data = null;
  }

  if (res.status === 401) {
    clearSession();
    const err = new Error('Phiên đăng nhập hết hạn hoặc chưa đăng nhập.');
    err.code = 401;
    throw err;
  }

  return { res, data };
}

/** Chỉ dùng cho join-exam (public), giữ nguyên header uniqueRequestId nếu có */
export async function joinExamFetch(path, options = {}) {
  const headers = {
    'Content-Type': 'application/json',
    ...options.headers,
  };

  if (USE_MOCK) {
    return mockJoinExamFetch(path, { ...options, headers });
  }

  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });
  let data = null;
  try {
    data = await res.json();
  } catch {
    data = null;
  }
  return { res, data };
}
