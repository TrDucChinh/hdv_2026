# Eureka Server

## Overview
Eureka Server đóng vai trò là Service Discovery registry trong hệ thống microservices. Các microservices đăng ký thông tin (IP, port) lên Eureka khi khởi động. Khi một service cần gọi service khác, nó sẽ truy vấn Eureka để lấy địa chỉ của service đích.

## Setup
- Service được build từ `Dockerfile` trong thư mục này.
- Source code nằm trong thư mục hiện tại.
- Dựa trên công nghệ Spring Cloud Netflix Eureka Server.
- Port: 8761

## Development
- Chạy cục bộ thông qua `docker-compose up --build eureka` từ thư mục gốc.
- Đây là service cơ sở, cần được khởi động trước các microservices khác.

## Build
```bash
# Build từ thư mục gốc
docker-compose build eureka

# Hoặc build trực tiếp từ context
docker build -f services/eureka/Dockerfile -t eureka ./services
```

## Endpoints
- Dashboard: `http://localhost:8761/`
- API chính:
  - `GET /eureka/apps`: Lấy danh sách các applications đã đăng ký
  - `GET /eureka/apps/{appId}`: Lấy thông tin chi tiết về một application

## Cấu hình quan trọng
- `eureka.client.register-with-eureka`: Thường đặt là `false` cho Eureka Server để tránh tự đăng ký chính nó.
- `eureka.client.fetch-registry`: Thường đặt là `false` cho Eureka Server để không lấy thông tin registry từ chính nó.
- `eureka.server.enable-self-preservation`: Thiết lập tính năng self-preservation của Eureka.