import React, { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { apiFetch, getAccessToken } from '../api';

export default function ExamDetailPage() {
  const { id } = useParams();
  const [exam, setExam] = useState(null);
  const [questions, setQuestions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      if (!getAccessToken()) {
        setError('Vui lòng đăng nhập để xem nội dung đề.');
        setLoading(false);
        return;
      }
      setLoading(true);
      setError(null);
      try {
        const [examRes, qRes] = await Promise.all([
          apiFetch(`/exams/${id}`),
          apiFetch(`/questions/exams/${id}`),
        ]);
        if (cancelled) return;
        if (examRes.data?.code === 200) setExam(examRes.data.result);
        else setError(examRes.data?.message || 'Không tải được đề thi.');
        if (qRes.data?.code === 200 && Array.isArray(qRes.data.result)) {
          setQuestions(qRes.data.result);
        }
      } catch (e) {
        if (!cancelled) setError(e.message || 'Không tải được nội dung. Vui lòng thử lại.');
      } finally {
        if (!cancelled) setLoading(false);
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [id]);

  if (loading) {
    return (
      <div className="page page-loading-quiet" role="status" aria-busy="true" aria-label="Đang tải">
        <div className="join-exam-spinner" aria-hidden />
      </div>
    );
  }

  return (
    <div className="page exam-detail-page">
      <nav className="breadcrumb">
        <Link to="/exams">← Danh sách kỳ thi</Link>
      </nav>
      {error && <div className="callout callout-warn">{error}</div>}
      {exam && (
        <>
          <header className="page-head">
            <h1>{exam.name}</h1>
            <p className="page-desc">{exam.description}</p>
            {exam.config && (exam.config.startTime || exam.config.endTime) && (
              <p className="muted small">
                Thời gian làm bài: {exam.config.startTime || '—'} — {exam.config.endTime || '—'}
              </p>
            )}
            <div className="hero-actions" style={{ marginTop: '1rem' }}>
              <Link to={`/join-exam/${id}`} className="btn btn-primary">
                Vào phòng thi
              </Link>
            </div>
          </header>

          <section className="questions-preview">
            <h2>Câu hỏi ({questions.length})</h2>
            {questions.length === 0 && <p className="muted">Chưa có câu hỏi cho kỳ thi này.</p>}
            <ol className="preview-list">
              {questions.map((q, idx) => (
                <li key={q.id || idx} className="preview-card">
                  <strong>Câu {idx + 1}</strong>
                  <p>{q.questionText}</p>
                  {q.choices?.length > 0 && (
                    <ul className="choice-preview">
                      {q.choices.map((c) => (
                        <li key={c.id || c.choiceLabel}>
                          <span className="choice-badge">{String(c.choiceLabel ?? '')}</span> {c.answerText}
                        </li>
                      ))}
                    </ul>
                  )}
                </li>
              ))}
            </ol>
          </section>
        </>
      )}
    </div>
  );
}
