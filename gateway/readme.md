# API Gateway

API Gateway là một phần quan trọng của hệ thống microservices. Nó cung cấp một điểm duy nhất để truy cập vào tất cả các microservices.

## Setup
- Service được build từ `Dockerfile` trong thư mục này.
- Source code nằm trong thư mục hiện tại.
- Dựa trên công nghệ Spring Cloud Gateway.
- Port: 8080

## Development
- Chạy cục bộ thông qua `docker-compose up --build gateway` từ thư mục gốc.
- Đảm bảo Eureka Server đã được khởi động.

## Build
```bash
# Build từ thư mục gốc
docker-compose build gateway

# Hoặc build trực tiếp
docker build -t gateway ./gateway
```

## Endpoints
- Base URL: `http://localhost:8080/`
- Các route chính:
  - `/auth/**` -> `auth-service`
  - `/exam/**` -> `exam-service`
  - `/history/**` -> `history-service`
  - `/join-exam/**` -> `join-exam-service`
  - `/notification/**` -> `notification-service`
  - `/question/**` -> `question-service`
  - `/student/**` -> `student-service`

## Cấu hình
Gateway được cấu hình trong file `application.yml` với các thông tin:
- Routes: định nghĩa các đường dẫn và dịch vụ đích
- CORS: cấu hình Cross-Origin Resource Sharing
- Eureka Client: cấu hình kết nối với Eureka Server

## Dependencies
- Eureka Server: Đăng ký service và phát hiện các service khác
- Spring Cloud Gateway: Định tuyến và load balancing các request 
