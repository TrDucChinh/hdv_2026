# Auth Service

## Overview
`AuthService` là một microservice chuyên biệt, chịu trách nhiệm xác thực danh tính người dùng (sinh viên), quản lý quá trình đăng ký, và xác minh tính hợp lệ của token truy cập. Service này được xây dựng bằng **Spring Boot (Java)** và sử dụng JWT (JSON Web Tokens) cho việc xác thực người dùng.

## Setup
- Được xây dựng bằng Dockerfile trong thư mục này.
- Mã nguồn nằm trong thư mục `src/`.
- Database: MySQL (schema: `auth_service_db`)
- Port: 8081

## Development
- Tài liệu API được định nghĩa trong `docs/api-specs/auth-service.yaml`.
- Chạy cục bộ thông qua `docker-compose up --build auth-service` từ thư mục gốc.
- Đảm bảo Eureka Server và MySQL đã được khởi động.

## Build
```bash
# Build từ thư mục gốc
docker-compose build auth-service
```

## Endpoints
- Base URL: `http://localhost:8081/`
- Các API chính:
  - **`POST /login`**
    *   **Mô tả:** Xác thực thông tin đăng nhập của sinh viên.
    *   **Request Body:** `LoginRequest` (chứa `username` và `password`).
    *   **Response:** `LoginResponse` (chứa `id`, `accessToken`, `refreshToken`).

  - **`POST /register`**
    *   **Mô tả:** Đăng ký một tài khoản sinh viên mới.
    *   **Request Body:** `RegisterRequest` (chứa `username`, `password`, `fullName`, `email`).
    *   **Response:** `RegisterResponse` (chứa `success: true/false`).

  - **`POST /introspect`**
    *   **Mô tả:** Kiểm tra tính hợp lệ của một token truy cập.
    *   **Request Body:** `IntrospectRequest` (chứa `token`).
    *   **Response:** `Boolean` (trả về `true` nếu token hợp lệ, ngược lại `false`).

## Dependencies
- **Eureka Server**: Đăng ký service
- **MySQL**: Lưu trữ dữ liệu
