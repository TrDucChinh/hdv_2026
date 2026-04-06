# History Service

## Overview
`HistoryService` là một entity service chịu trách nhiệm quản lý lịch sử các lần làm bài của sinh viên. Điều này bao gồm việc khởi tạo một bản ghi lịch sử khi sinh viên bắt đầu làm bài, cập nhật bản ghi đó với các câu trả lời và điểm số, cũng như truy vấn thông tin lịch sử. Service này được xây dựng bằng **Spring Boot (Java)**.

## Setup
- Được xây dựng bằng Dockerfile trong thư mục này.
- Mã nguồn nằm trong thư mục `src/`.
- Database: MySQL (schema: `history_service_db`)
- Port: 8087

## Development
- Tài liệu API được định nghĩa trong `docs/api-specs/history-service.yaml`.
- Chạy cục bộ thông qua `docker-compose up --build history-service` từ thư mục gốc.
- Đảm bảo Eureka Server và MySQL đã được khởi động.

## Build
```bash
# Build từ thư mục gốc
docker-compose build history-service
```

## Endpoints
- Base URL: `http://localhost:8087/`
- Các API chính:
  - **`POST /{examId}`**
    - **Mô tả:** Khởi tạo một bản ghi lịch sử mới cho một sinh viên khi bắt đầu làm một bài thi cụ thể.
    - **Request Header:** `username` (Tên đăng nhập của sinh viên).
    - **Path Variable:** `examId` (ID của bài thi).
    - **Response:** `HistoryResponse` (Thông tin bản ghi lịch sử vừa được tạo).

  - **`POST /{historyId}/answer`**
    - **Mô tả:** Cập nhật bản ghi lịch sử với các câu trả lời của sinh viên.
    - **Path Variable:** `historyId` (ID của bản ghi lịch sử làm bài).
    - **Request Body:** `AnswerRequest` (Chứa danh sách câu trả lời của sinh viên).
    - **Response:** `HistoryResponse` (Thông tin bản ghi lịch sử đã được cập nhật).

  - **`GET /{historyId}`**
    - **Mô tả:** Lấy thông tin chi tiết của một bản ghi lịch sử làm bài dựa trên ID của nó.
    - **Path Variable:** `historyId` (ID của bản ghi lịch sử).
    - **Response:** `HistoryResponse` (Thông tin chi tiết của lịch sử làm bài).


## Dependencies
- **Eureka Server**: Đăng ký service
- **MySQL**: Lưu trữ dữ liệu
