# Notification Service

## Overview
`NotificationService` là một utility service chuyên trách việc gửi thông báo qua email đến người dùng. Nó cung cấp một API để các service khác có thể yêu cầu gửi email, đồng thời cũng có khả năng lắng nghe các sự kiện từ Kafka để tự động gửi các email tương ứng. Service này được xây dựng bằng **Spring Boot (Java)**.

## Setup
- Biến môi trường: `MAIL_KEY` (API key Brevo), `MAIL_SENDER_EMAIL` (địa chỉ From — phải đã xác minh trên Brevo), tùy chọn `MAIL_SENDER_NAME`.
- Được xây dựng bằng Dockerfile trong thư mục này.
- Mã nguồn nằm trong thư mục `src/`.
- Port: 8085

## Development
- Tài liệu API được định nghĩa trong `docs/api-specs/notification-service.yaml`.
- Chạy cục bộ thông qua `docker-compose up --build notification-service` từ thư mục gốc.
- Đảm bảo Eureka Server, Kafka và MySQL đã được khởi động.

## Build
```bash
# Build từ thư mục gốc
docker-compose build notification-service
```

## Endpoints
- Base URL: `http://localhost:8085/`
- Các API chính:
    *   **`POST /send`**
        *   **Mô tả:** Gửi một email theo yêu cầu.
        *   **Request Body:** `SendEmailRequest` (chứa thông tin người nhận `to`, tiêu đề `subject`, nội dung `htmlContent`).
        *   **Response:** `EmailResponse` 
        
## Kafka Topics

Lắng nghe topic `notification-kafka-topic` và gửi thông báo đến người dùng qua email.

## Dependencies
- **Eureka Server**: Đăng ký service
- **Kafka:** Lắng nghe các yêu cầu gửi email từ các service khác.