import React from 'react';
import { Link } from 'react-router-dom';
import { getAccessToken } from '../api';

export default function HomePage() {
  const loggedIn = !!getAccessToken();

  return (
    <div className="page home-page">
      <section className="hero">
        <p className="hero-kicker">QuizNow</p>
        <h1 className="hero-title">Làm bài và theo dõi kỳ thi của bạn</h1>
        <p className="hero-lead">
          Sinh viên sử dụng tài khoản do nhà trường cấp để đăng nhập, xem danh sách kỳ thi và vào phòng thi khi đến giờ.
        </p>
        <div className="hero-actions">
          {!loggedIn && (
            <Link to="/auth" className="btn btn-primary">
              Đăng nhập
            </Link>
          )}
          <Link to="/exams" className="btn btn-secondary">
            Danh sách kỳ thi
          </Link>
          <Link to="/join-exam/3" className="btn btn-outline">
            Vào phòng thi
          </Link>
        </div>
      </section>

      <section className="feature-grid" aria-label="Hướng dẫn nhanh">
        {!loggedIn && (
          <article className="feature-card">
            <h2>Đăng nhập</h2>
            <p>Dùng tên đăng nhập và mật khẩu đã được quản trị viên tạo và gửi cho bạn.</p>
            <Link to="/auth" className="text-link">
              Đăng nhập
            </Link>
          </article>
        )}
        <article className="feature-card">
          <h2>Kỳ thi</h2>
          <p>Sau khi đăng nhập, bạn có thể xem các kỳ thi được mở và thông tin từng đề.</p>
          <Link to="/exams" className="text-link">
            Xem kỳ thi
          </Link>
        </article>
        <article className="feature-card">
          <h2>Phòng thi</h2>
          <p>Nhập tài khoản đã cấp để vào đề và làm bài trong thời gian quy định.</p>
          <Link to="/join-exam/3" className="text-link">
            Vào phòng thi
          </Link>
        </article>
      </section>
    </div>
  );
}
