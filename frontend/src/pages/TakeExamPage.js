import React, { useState, useEffect, useCallback } from 'react';
import { Link, useParams } from 'react-router-dom';
import { joinExamFetch, getAccessToken, getAuthUsername } from '../api';

function ExamQuestions({ examData, examId }) {
  const [selectedAnswers, setSelectedAnswers] = useState({});
  const [submitLoading, setSubmitLoading] = useState(false);
  const [submitError, setSubmitError] = useState(null);
  const [submitSuccess, setSubmitSuccess] = useState(false);
  const [submitResponse, setSubmitResponse] = useState(null);

  const handleAnswerChange = (questionId, choiceLabel) => {
    setSelectedAnswers({
      ...selectedAnswers,
      [questionId]: choiceLabel,
    });
  };

  const handleSubmit = async () => {
    setSubmitLoading(true);
    setSubmitError(null);
    try {
      const uniqueRequestId = localStorage.getItem('uniqueRequestId');
      const username = getAuthUsername() || localStorage.getItem('username');
      if (!uniqueRequestId || !username) {
        throw new Error('Thông tin xác thực không hợp lệ');
      }
      const { data } = await joinExamFetch(`/join-exam/submit/${examId}`, {
        method: 'POST',
        headers: {
          uniqueRequestId,
        },
        body: JSON.stringify({
          answers: selectedAnswers,
          username,
        }),
      });
      if (data?.code === 200 && data.result) {
        setSubmitResponse(data);
        setSubmitSuccess(true);
      } else {
        setSubmitError(data?.message || 'Nộp bài thất bại.');
      }
    } catch (err) {
      setSubmitError(`Có lỗi khi nộp bài: ${err}`);
    } finally {
      setSubmitLoading(false);
    }
  };

  const allQuestionsAnswered = examData.questions.every((question) => selectedAnswers[question.id]);

  if (submitSuccess && submitResponse?.result) {
    const result = submitResponse.result;
    return (
      <div className="exam-container">
        <div className="success-message">
          <h2>Nộp bài thành công!</h2>
          <div className="score-display">
            <h3>Số câu đúng</h3>
            <div className="score">{result.score}</div>
          </div>
          <div className="result-details">
            <h3>Chi tiết bài làm</h3>
            {result.answers?.map((answer) => (
              <div key={answer.id} className="result-question-card">
                <div className="question-text">
                  <h4>Câu hỏi: {answer.question}</h4>
                </div>
                <div className={`student-answer ${answer.correct ? 'correct-answer' : 'wrong-answer'}`}>
                  <p>
                    Đáp án của bạn: <strong>{answer.studentAnswer}</strong>
                    {answer.correct ? (
                      <span className="correct-indicator"> ✓ Đúng</span>
                    ) : (
                      <span className="wrong-indicator"> ✗ Sai</span>
                    )}
                  </p>
                </div>
              </div>
            ))}
          </div>
          <p className="muted">Cảm ơn bạn đã hoàn thành bài kiểm tra.</p>
          <Link to="/exams" className="btn btn-secondary" style={{ marginTop: '1rem', display: 'inline-block' }}>
            ← Về danh sách kỳ thi
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div className="exam-container">
      <div className="exam-header">
        <h1>{examData.name}</h1>
        <p>{examData.description}</p>
      </div>
      <div className="questions-list">
        {examData.questions.map((question, index) => (
          <div key={question.id} className="question-card">
            <div className="question-header">
              <h2>Câu hỏi {index + 1}</h2>
            </div>
            <div className="question-text">
              <p>{question.questionText}</p>
              {question.questionImageUrl && (
                <img src={question.questionImageUrl} alt={`Hình ảnh câu hỏi ${index + 1}`} className="question-image" />
              )}
            </div>
            <div className="choices-list">
              {question.choices.map((choice) => (
                <div key={choice.id} className="choice-item">
                  <label className="choice-label">
                    <input
                      type="radio"
                      name={`question-${question.id}`}
                      value={choice.choiceLabel}
                      checked={selectedAnswers[question.id] === choice.choiceLabel}
                      onChange={() => handleAnswerChange(question.id, choice.choiceLabel)}
                    />
                    <span className="choice-text">
                      <strong>{choice.choiceLabel}.</strong> {choice.answerText}
                    </span>
                    {choice.answerImageUrl && (
                      <img src={choice.answerImageUrl} alt={`Hình ảnh đáp án ${choice.choiceLabel}`} className="answer-image" />
                    )}
                  </label>
                </div>
              ))}
            </div>
          </div>
        ))}
      </div>
      <div className="submit-section">
        {submitError && <div className="error-message">{submitError}</div>}
        <button type="button" className="btn btn-primary submit-wide" onClick={handleSubmit} disabled={submitLoading || !allQuestionsAnswered}>
          {submitLoading ? 'Đang xử lý…' : 'Nộp bài'}
        </button>
        {!allQuestionsAnswered && <p className="warning-message">Vui lòng trả lời tất cả các câu hỏi trước khi nộp bài</p>}
      </div>
    </div>
  );
}

export default function TakeExamPage() {
  const { examId } = useParams();
  const [username, setUsername] = useState(() => getAuthUsername() || '');
  const [password, setPassword] = useState('');
  const [examData, setExamData] = useState(null);
  const canAutoJoin =
    !!getAccessToken() && !!getAuthUsername() && !!sessionStorage.getItem('examJoinPassword');
  const [loading, setLoading] = useState(canAutoJoin);
  const [error, setError] = useState(null);
  const [uniqueRequestId, setUniqueRequestId] = useState(null);
  const [showStatus, setShowStatus] = useState(false);

  const joinExamWithCredentials = useCallback(
    async (user, pass) => {
      setLoading(true);
      setError(null);
      const newUniqueRequestId = Date.now().toString();
      setUniqueRequestId(newUniqueRequestId);
      localStorage.setItem('uniqueRequestId', newUniqueRequestId);
      localStorage.setItem('username', user);
      setShowStatus(true);
      try {
        const { data } = await joinExamFetch(`/join-exam/join/${examId}`, {
          method: 'POST',
          headers: {
            uniqueRequestId: newUniqueRequestId,
          },
          body: JSON.stringify({ username: user, password: pass }),
        });
        if (data?.code === 200 && data.result) {
          setExamData(data.result);
          setShowStatus(false);
        } else {
          setError(data?.message || 'Không tải được đề thi. Vui lòng thử lại.');
          setShowStatus(false);
        }
      } catch (err) {
        setError(`Có lỗi xảy ra: ${err}`);
        setShowStatus(false);
      } finally {
        setLoading(false);
      }
    },
    [examId],
  );

  useEffect(() => {
    if (!examId) return;
    const token = getAccessToken();
    const savedUser = getAuthUsername();
    const savedPass = sessionStorage.getItem('examJoinPassword');
    if (!token || !savedUser || !savedPass) return;
    void joinExamWithCredentials(savedUser, savedPass);
  }, [examId, joinExamWithCredentials]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    await joinExamWithCredentials(username, password);
  };

  const showJoinLoader = !examData && (loading || showStatus);

  return (
    <>
      {examData ? (
        <ExamQuestions examData={examData} examId={examId} />
      ) : showJoinLoader ? (
        <div className="page take-exam-page join-exam-loading-page" role="status" aria-busy="true" aria-label="Đang tải">
          <div className="join-exam-loading join-exam-loading--quiet">
            <div className="join-exam-spinner" aria-hidden />
          </div>
        </div>
      ) : (
        <div className="page take-exam-page">
          <nav className="breadcrumb">
            <Link to="/">Trang chủ</Link>
            <span className="sep">/</span>
            <Link to="/exams">Kỳ thi</Link>
            <span className="sep">/</span>
            <span>Phòng thi</span>
          </nav>
          <div className="login-container">
            <div className="login-form panel">
              <h1 className="panel-title">Phòng thi</h1>
              <p className="panel-sub">Đăng nhập bằng tài khoản do quản trị viên cấp để bắt đầu làm bài.</p>
              <form onSubmit={handleSubmit}>
                <label className="field">
                  <span>Tên đăng nhập</span>
                  <input type="text" value={username} onChange={(e) => setUsername(e.target.value)} required autoComplete="username" />
                </label>
                <label className="field">
                  <span>Mật khẩu</span>
                  <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required autoComplete="current-password" />
                </label>
                {error && <div className="error-message">{error}</div>}
                <button type="submit" className="btn btn-primary btn-block" disabled={loading}>
                  Bắt đầu làm bài
                </button>
              </form>
            </div>
          </div>
        </div>
      )}
    </>
  );
}
