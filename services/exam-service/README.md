# Exam Service

## Overview
`ExamService` là một entity service chịu trách nhiệm quản lý toàn bộ thông tin liên quan đến các bài thi bao gồm việc tạo mới, truy vấn thông tin chi tiết, cấu hình thời gian của bài thi. Service này được xây dựng bằng **Spring Boot (Java)**.

## Setup
- Được xây dựng bằng Dockerfile trong thư mục này.
- Mã nguồn nằm trong thư mục `src/`.
- Database: MySQL (schema: `exam_service_db`)
- Port: 8083

## Development
- Tài liệu API được định nghĩa trong `docs/api-specs/exam-service.yaml`.
- Chạy cục bộ thông qua `docker-compose up --build exam-service` từ thư mục gốc.
- Đảm bảo Eureka Server và MySQL đã được khởi động.

## Build
```bash
# Build từ thư mục gốc
docker-compose build exam-service
```

## Endpoints
- Base URL: `http://localhost:8083/`
- Các API chính:
  - **`POST /`**
    - **Mô tả:** Tạo một bài kiểm tra mới.
    - **Request Body:** `ExamRequest`
    - **Response:** `Exam` (thông tin bài thi vừa được tạo).

  - **`GET /{id}`**
    - **Mô tả:** Lấy thông tin chi tiết của một bài kiểm tra dựa trên ID.
    - **Path Variable:** `id` (ID của bài thi).
    - **Response:** `Exam` (thông tin chi tiết của bài thi).

  - **`GET /`**
    - **Mô tả:** Lấy danh sách tất cả các bài kiểm tra.
    - **Response:** `List<Exam>` (danh sách các bài thi).

  - **`GET /{examId}/config`**
    - **Mô tả:** Lấy thông tin cấu hình cụ thể của một bài thi.
    - **Path Variable:** `examId` (ID của bài thi).
    - **Response:** `ExamConfig` (đối tượng chứa các thông tin cấu hình của bài thi).


## Dependencies
- **Eureka Server**: Đăng ký service
- **MySQL**: Lưu trữ dữ liệu
