# Student Service

## Overview
`StudentService` là một entity service chịu trách nhiệm quản lý thông tin hồ sơ chi tiết của sinh viên. Các chức năng bao gồm tạo mới hồ sơ sinh viên, truy vấn thông tin sinh viên theo các ID khác nhau (ID sinh viên, ID người dùng từ `AuthService`), và lấy thông tin cụ thể như email. Service này được xây dựng bằng **Spring Boot (Java)**.

## Setup
- Được xây dựng bằng Dockerfile trong thư mục này.
- Mã nguồn nằm trong thư mục `src/`.
- Database: MySQL (schema: `student_service_db`)
- Port: 8082

## Development
- Tài liệu API được định nghĩa trong `docs/api-specs/student-service.yaml`.
- Chạy cục bộ thông qua `docker-compose up --build student-service` từ thư mục gốc.
- Đảm bảo Eureka Server và MySQL đã được khởi động.

## Build
```bash
# Build từ thư mục gốc
docker-compose build student-service
```

## Endpoints
- Base URL: `http://localhost:8082/`
- Các API chính:
    *   **`POST /`**
        *   **Mô tả:** Tạo một hồ sơ sinh viên mới trong hệ thống. 
        *   **Request Body:** `StudentCreateRequest` (chứa thông tin như userId, họ tên, email, username).
        *   **Response:** `StudentResponse` (thông tin hồ sơ sinh viên vừa được tạo).

    *   **`GET /{id}`**
        *   **Mô tả:** Lấy thông tin chi tiết của một sinh viên dựa trên ID nội bộ của sinh viên.
        *   **Path Variable:** `id` (ID của sinh viên).
        *   **Response:** `StudentResponse` (thông tin chi tiết của sinh viên).

    *   **`GET /user/{userId}`**
        *   **Mô tả:** Lấy thông tin chi tiết của một sinh viên dựa trên `userId`.
        *   **Path Variable:** `userId` (ID người dùng từ `AuthService`).
        *   **Response:** `StudentResponse` (thông tin chi tiết của sinh viên).

    *   **`GET /find-email/{username}`**
        *   **Mô tả:** Lấy địa chỉ email của một sinh viên dựa trên `username`.
        *   **Path Variable:** `username` (Tên đăng nhập của sinh viên).
        *   **Response:** `String` (Địa chỉ email của sinh viên).

## Dependencies
- **Eureka Server**: Đăng ký service
- **MySQL**: Lưu trữ dữ liệu
