import React, { useState } from 'react';
import { apiFetch, getAccessToken } from '../api';

export default function StudentsPage() {
  const [studentId, setStudentId] = useState('');
  const [student, setStudent] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const needsAuth = !getAccessToken();

  const handleLookup = async (e) => {
    e.preventDefault();
    if (needsAuth) {
      setError('Vui lòng đăng nhập để xem thông tin.');
      return;
    }
    setLoading(true);
    setError(null);
    setStudent(null);
    try {
      const { data } = await apiFetch(`/students/${encodeURIComponent(studentId.trim())}`);
      if (data?.code === 200 && data.result) {
        setStudent(data.result);
      } else {
        setError(data?.message || 'Không tìm thấy thông tin.');
      }
    } catch (err) {
      setError(err.message || 'Không tải được. Vui lòng thử lại.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="page students-page">
      <header className="page-head">
        <h1>Thông tin sinh viên</h1>
        <p className="page-desc">Nhập mã sinh viên do quản trị viên cung cấp.</p>
      </header>

      {needsAuth && <div className="callout callout-warn">Vui lòng đăng nhập trước.</div>}

      <form onSubmit={handleLookup} className="inline-form">
        <label className="field inline">
          <span>Mã sinh viên</span>
          <input
            type="text"
            inputMode="numeric"
            value={studentId}
            onChange={(e) => setStudentId(e.target.value)}
            placeholder="Nhập mã"
            required
          />
        </label>
        <button type="submit" className="btn btn-primary" disabled={loading || needsAuth}>
          {loading ? 'Đang tải…' : 'Xem'}
        </button>
      </form>

      {error && <p className="form-error">{error}</p>}

      {student && (
        <div className="panel student-card">
          <h2>Hồ sơ</h2>
          <dl className="kv">
            <dt>Mã hồ sơ</dt>
            <dd>{student.id}</dd>
            <dt>Họ và tên</dt>
            <dd>{student.fullName}</dd>
            <dt>Email</dt>
            <dd>{student.email}</dd>
            <dt>Tên đăng nhập</dt>
            <dd>{student.username}</dd>
          </dl>
        </div>
      )}
    </div>
  );
}
