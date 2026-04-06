/**
 * Phản hồi giả lập để test giao diện khi không chạy gateway/backend.
 * Bật: REACT_APP_MOCK_API=true
 */

const delay = (ms = 280) => new Promise((r) => setTimeout(r, ms));

function jsonResponse(data, status = 200) {
  return {
    res: { status, ok: status >= 200 && status < 300 },
    data,
  };
}

const MOCK_EXAMS = [
  { id: 1, name: 'Math Midterm', description: 'Midterm exam for Algebra', config: { startTime: '2020-06-01 10:00:00', endTime: '2030-06-01 10:00:00' } },
  { id: 2, name: 'Science Final', description: 'Final exam for Physics', config: { startTime: '2020-06-02 10:00:00', endTime: '2030-06-02 10:00:00' } },
  { id: 3, name: 'Đề thi mẫu (mock)', description: 'Đề có đủ câu hỏi + đáp án để test join-exam', config: { startTime: '2020-06-01 10:00:00', endTime: '2030-06-01 10:00:00' } },
  { id: 4, name: 'Tiếng Việt - Ôn tập', description: 'Kiểm tra nhanh kiến thức từ loại', config: { startTime: '2024-01-01 08:00:00', endTime: '2035-12-31 23:59:59' } },
  { id: 5, name: 'Tin học đại cương', description: 'Hệ điều hành, mạng, phần cứng cơ bản', config: { startTime: '2024-02-01 08:00:00', endTime: '2035-12-31 23:59:59' } },
];

const MOCK_QUESTIONS_BY_EXAM = {
  1: [
    { id: 1, questionText: 'What is 2 + 2?', choices: [{ id: 1, choiceLabel: 'A', answerText: '3' }, { id: 2, choiceLabel: 'B', answerText: '4' }, { id: 3, choiceLabel: 'C', answerText: '5' }, { id: 4, choiceLabel: 'D', answerText: '6' }] },
    { id: 2, questionText: 'Solve for x: 2x + 3 = 7', choices: [{ id: 5, choiceLabel: 'A', answerText: 'x = 1' }, { id: 6, choiceLabel: 'B', answerText: 'x = 2' }, { id: 7, choiceLabel: 'C', answerText: 'x = 3' }, { id: 8, choiceLabel: 'D', answerText: 'x = 4' }] },
  ],
  2: [
    { id: 3, questionText: 'What is the speed of light?', choices: [{ id: 9, choiceLabel: 'A', answerText: '300,000 km/s' }, { id: 10, choiceLabel: 'B', answerText: '150,000 km/s' }, { id: 11, choiceLabel: 'C', answerText: '450,000 km/s' }, { id: 12, choiceLabel: 'D', answerText: '600,000 km/s' }] },
  ],
  3: [
    { id: 4, questionText: '1 + 3 = ?', choices: [{ id: 13, choiceLabel: 'A', answerText: '3' }, { id: 14, choiceLabel: 'B', answerText: '4' }, { id: 15, choiceLabel: 'C', answerText: '5' }, { id: 16, choiceLabel: 'D', answerText: '6' }] },
    { id: 5, questionText: 'x + 2 = 4, find x?', choices: [{ id: 17, choiceLabel: 'A', answerText: 'x = 1' }, { id: 18, choiceLabel: 'B', answerText: 'x = 2' }, { id: 19, choiceLabel: 'C', answerText: 'x = 3' }, { id: 20, choiceLabel: 'D', answerText: 'x = 5' }] },
    { id: 6, questionText: 'Đại dương lớn nhất Trái Đất là?', choices: [{ id: 21, choiceLabel: 'A', answerText: 'Atlantic' }, { id: 22, choiceLabel: 'B', answerText: 'Indian' }, { id: 23, choiceLabel: 'C', answerText: 'Pacific' }, { id: 24, choiceLabel: 'D', answerText: 'Arctic' }] },
  ],
  4: [
    { id: 7, questionText: 'Trong câu "Bạn học giỏi", từ nào là động từ?', choices: [{ id: 25, choiceLabel: 'A', answerText: 'Bạn' }, { id: 26, choiceLabel: 'B', answerText: 'học' }, { id: 27, choiceLabel: 'C', answerText: 'giỏi' }, { id: 28, choiceLabel: 'D', answerText: 'không có' }] },
    { id: 8, questionText: 'Số kết quả của phép tính 15 - 7 là?', choices: [{ id: 29, choiceLabel: 'A', answerText: '6' }, { id: 30, choiceLabel: 'B', answerText: '7' }, { id: 31, choiceLabel: 'C', answerText: '8' }, { id: 32, choiceLabel: 'D', answerText: '9' }] },
  ],
  5: [
    { id: 9, questionText: 'Giao thức nào thường dùng cho trang web?', choices: [{ id: 33, choiceLabel: 'A', answerText: 'FTP' }, { id: 34, choiceLabel: 'B', answerText: 'HTTP' }, { id: 35, choiceLabel: 'C', answerText: 'SSH' }, { id: 36, choiceLabel: 'D', answerText: 'SMTP' }] },
    { id: 10, questionText: 'CPU là viết tắt của cụm từ tiếng Anh nào?', choices: [{ id: 37, choiceLabel: 'A', answerText: 'Central Processing Unit' }, { id: 38, choiceLabel: 'B', answerText: 'Computer Personal Unit' }, { id: 39, choiceLabel: 'C', answerText: 'Core Program Utility' }, { id: 40, choiceLabel: 'D', answerText: 'Cached Page Upload' }] },
  ],
};

const MOCK_STUDENTS = {
  1: { id: 1, userId: 1, fullName: 'John Doe', email: 'chinh12apt@gmail.com', username: 'nhom3' },
  2: { id: 2, userId: 2, fullName: 'Jane Smith', email: 'chinh12apt@gmail.com', username: 'chinhtd' },
  3: { id: 3, userId: 3, fullName: 'Bob Jones', email: 'chinh12apt@gmail.com', username: 'ducchinh' },
  4: { id: 4, userId: 4, fullName: 'Demo Sinh viên', email: 'demo@localhost.test', username: 'demo' },
  5: { id: 5, userId: 5, fullName: 'Nguyễn Văn A', email: 'sv01@ptit.edu.vn', username: 'sv01' },
  6: { id: 6, userId: 6, fullName: 'Trần Thị B', email: 'sv02@ptit.edu.vn', username: 'sv02' },
  7: { id: 7, userId: 7, fullName: 'Lê Văn C', email: 'sv03@ptit.edu.vn', username: 'sv03' },
  8: { id: 8, userId: 8, fullName: 'Sinh viên Test PTIT', email: 'test@ptit.edu.vn', username: 'ptit_test' },
};

function examById(id) {
  const n = Number(id);
  return MOCK_EXAMS.find((e) => e.id === n) || null;
}

function hasBearer(authHeader) {
  return authHeader && String(authHeader).includes('Bearer ');
}

export async function mockApiFetch(path, options = {}) {
  await delay();
  const method = (options.method || 'GET').toUpperCase();
  const auth = options.headers?.Authorization;

  if (path === '/auth/login' && method === 'POST') {
    let body = {};
    try {
      body = JSON.parse(options.body || '{}');
    } catch {
      body = {};
    }
    if (!body.username || !body.password) {
      return jsonResponse({ code: 400, message: 'Thiếu thông tin đăng nhập.' }, 200);
    }
    return jsonResponse({
      code: 200,
      result: {
        id: 1,
        accessToken: 'mock-access-token-dev',
        refreshToken: 'mock-refresh-token-dev',
      },
    });
  }

  if (!hasBearer(auth)) {
    const err = new Error('Phiên đăng nhập hết hạn hoặc chưa đăng nhập.');
    err.code = 401;
    throw err;
  }

  if (path === '/exams' && method === 'GET') {
    return jsonResponse({ code: 200, result: MOCK_EXAMS });
  }

  const examMatch = path.match(/^\/exams\/(\d+)$/);
  if (examMatch && method === 'GET') {
    const ex = examById(examMatch[1]);
    if (!ex) return jsonResponse({ code: 404, message: 'Không tìm thấy đề.' }, 200);
    return jsonResponse({ code: 200, result: ex });
  }

  const qMatch = path.match(/^\/questions\/exams\/(\d+)$/);
  if (qMatch && method === 'GET') {
    const list = MOCK_QUESTIONS_BY_EXAM[Number(qMatch[1])] || [];
    return jsonResponse({ code: 200, result: list });
  }

  const stMatch = path.match(/^\/students\/(\d+)$/);
  if (stMatch && method === 'GET') {
    const s = MOCK_STUDENTS[Number(stMatch[1])];
    if (!s) return jsonResponse({ code: 404, message: 'Không tìm thấy sinh viên.' }, 200);
    return jsonResponse({ code: 200, result: s });
  }

  return jsonResponse({ code: 404, message: 'Mock: chưa hỗ trợ API này.' }, 200);
}

export async function mockJoinExamFetch(path, options = {}) {
  await delay(200);

  const statusMatch = path.match(/^\/join-exam\/status\/(.+)$/);
  if (statusMatch && (options.method || 'GET').toUpperCase() === 'GET') {
    return jsonResponse({ code: 200, result: 'Đang xử lý' });
  }

  const joinMatch = path.match(/^\/join-exam\/join\/(\d+)$/);
  if (joinMatch && (options.method || 'GET').toUpperCase() === 'POST') {
    const examId = Number(joinMatch[1]);
    const ex = examById(examId);
    const qs = MOCK_QUESTIONS_BY_EXAM[examId];
    if (!ex || !qs) {
      return jsonResponse({ code: 404, message: 'Không tìm thấy kỳ thi hoặc chưa có câu hỏi.' }, 200);
    }
    return jsonResponse({
      code: 200,
      result: {
        name: ex.name,
        description: ex.description,
        questions: qs.map((q) => ({
          id: q.id,
          questionText: q.questionText,
          questionImageUrl: null,
          choices: q.choices.map((c) => ({
            id: c.id,
            choiceLabel: c.choiceLabel,
            answerText: c.answerText,
            answerImageUrl: null,
          })),
        })),
      },
    });
  }

  const subMatch = path.match(/^\/join-exam\/submit\/(\d+)$/);
  if (subMatch && (options.method || 'GET').toUpperCase() === 'POST') {
    let body = {};
    try {
      body = JSON.parse(options.body || '{}');
    } catch {
      body = {};
    }
    const examId = Number(subMatch[1]);
    const qs = MOCK_QUESTIONS_BY_EXAM[examId] || [];
    const answers = qs.map((q, i) => ({
      id: q.id,
      question: q.questionText,
      studentAnswer: body.answers?.[q.id] || '',
      correct: true,
    }));
    return jsonResponse({
      code: 200,
      result: {
        score: qs.length,
        answers,
      },
    });
  }

  return jsonResponse({ code: 404, message: 'Mock: chưa hỗ trợ.' }, 200);
}
