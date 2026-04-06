# Thử giao diện trên máy (không cần Docker cho phần React)

## 1. Chạy frontend (mặc định có **mock API**, không cần backend)

Trong thư mục `frontend`:

```bash
npm install
npm start
```

File **`.env.development`** đã bật `REACT_APP_MOCK_API=true` — giao diện dùng dữ liệu giả trong `src/mock/apiMock.js`, **không gọi** `localhost:8080`, nên hết lỗi **Failed to fetch** khi chỉ test UI.

Mở trình duyệt: **http://localhost:3000**

### Gọi API thật (gateway đang chạy)

Tạo **`frontend/.env.local`**:

```env
REACT_APP_MOCK_API=false
REACT_APP_API_BASE=http://localhost:8080
```

Khởi động lại `npm start`. Chi tiết backend: [docs/local-dev.md](../docs/local-dev.md).

---

## 3. Dữ liệu mẫu để nhập trên giao diện (sau khi DB đã seed)

Dữ liệu nằm trong script **`scripts/mysql/init-sample-data.sql`** (mật khẩu đã hash sẵn trong DB).

### Đăng nhập (`/auth`) và phòng thi (`/join-exam/...`)

| Tên đăng nhập | Mật khẩu |
|---------------|----------|
| `nhom3`       | `123456` |
| `chinhtd`     | `123456` |
| `ducchinh`    | `123456` |
| `demo`        | `123456` |
| `sv01`        | `123456` |
| `sv02`        | `123456` |
| `sv03`        | `123456` |
| `ptit_test`   | `123456` |

Có thể dùng **bất kỳ** tài khoản nào ở bảng trên cho **Đăng nhập** và cho **Phòng thi** (cùng mật khẩu).

### Tra cứu hồ sơ (`/students`)

Nhập **mã sinh viên** (ID trong bảng `student` sau khi seed đầy đủ): **1, 2, 3, 4, 5, 6, 7, 8** (thử lần lượt để xem từng hồ sơ). Cần **đã đăng nhập** trước.

### Kỳ thi & phòng thi

Sau khi đăng nhập, vào **Kỳ thi** để xem danh sách. Hoặc mở trực tiếp (thay `số đề` bằng 1–5):

- Ví dụ phòng thi: http://localhost:3000/join-exam/3  
- Hoặc: `/join-exam/1`, `/join-exam/2`, `/join-exam/4`, `/join-exam/5`

| ID đề (ước lượng) | Tên gợi nhớ |
|-------------------|-------------|
| 1 | Math Midterm |
| 2 | Science Final |
| 3 | Đề thi mẫu (mock) |
| 4 | Tiếng Việt - Ôn tập |
| 5 | Tin học đại cương |

---

## 4. Nạp lại dữ liệu mẫu trong MySQL

Nếu bạn tự cài MySQL (không dùng Docker): chạy lần lượt `scripts/mysql/create-sod-databases.sql` rồi `scripts/mysql/init-sample-data.sql` bằng MySQL Workbench hoặc client tương tự.

Nếu dùng Docker chỉ cho MySQL: volume mới sẽ tự chạy các file đó khi container khởi tạo lần đầu.
