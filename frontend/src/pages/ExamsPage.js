import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { apiFetch, getAccessToken } from '../api';

export default function ExamsPage() {
  const [exams, setExams] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      if (!getAccessToken()) {
        setError('Vui lòng đăng nhập để xem danh sách kỳ thi.');
        setLoading(false);
        return;
      }
      setLoading(true);
      setError(null);
      try {
        const { data } = await apiFetch('/exams');
        if (cancelled) return;
        if (data?.code === 200 && Array.isArray(data.result)) {
          setExams(data.result);
        } else {
          setError(data?.message || 'Không tải được danh sách.');
        }
      } catch (e) {
        if (!cancelled) setError(e.message || 'Không tải được danh sách. Vui lòng thử lại.');
      } finally {
        if (!cancelled) setLoading(false);
      }
    })();
    return () => {
      cancelled = true;
    };
  }, []);

  if (loading) {
    return (
      <div className="page page-loading-quiet" role="status" aria-busy="true" aria-label="Đang tải">
        <div className="join-exam-spinner" aria-hidden />
      </div>
    );
  }

  return (
    <div className="page exams-page">
      <header className="page-head">
        <h1>Danh sách kỳ thi</h1>
        <p className="page-desc">Các kỳ thi được mở cho bạn.</p>
      </header>
      {error && <div className="callout callout-warn">{error}</div>}
      {!error && exams.length === 0 && <p className="muted">Hiện chưa có kỳ thi nào.</p>}
      <ul className="exam-list">
        {exams.map((exam) => (
          <li key={exam.id} className="exam-list-item">
            <div>
              <h2>{exam.name}</h2>
              <p className="muted">{exam.description || '—'}</p>
            </div>
            <div className="exam-list-actions">
              <Link to={`/exams/${exam.id}`} className="btn btn-secondary btn-sm">
                Chi tiết đề
              </Link>
              <Link to={`/join-exam/${exam.id}`} className="btn btn-outline btn-sm">
                Vào phòng thi
              </Link>
            </div>
          </li>
        ))}
      </ul>
    </div>
  );
}
