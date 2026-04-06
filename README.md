# QuizNow - Hệ thống thi trắc nghiệm trực tuyến

[![Stars](https://img.shields.io/github/stars/hungdn1701/microservices-assignment-starter?style=social)](https://github.com/hungdn1701/microservices-assignment-starter/stargazers)
[![Forks](https://img.shields.io/github/forks/hungdn1701/microservices-assignment-starter?style=social)](https://github.com/hungdn1701/microservices-assignment-starter/network/members)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

> 
**QuizNow** tự động hóa quy trình **sinh viên đăng nhập, vào làm bài thi trắc nghiệm trong khung giờ cho phép, nhận câu hỏi, nộp bài, được chấm điểm và lưu lịch sử**, đồng thời **gửi email thông báo** (bắt đầu làm bài / kết quả) qua luồng bất đồng bộ. Giải pháp theo hướng **SOA / microservices**: **React** chỉ gọi **API Gateway**; các **dịch vụ Spring Boot** tách **database theo bounded context** (schema riêng trên MySQL), đăng ký qua **Eureka**, gọi nội bộ bằng **OpenFeign**, sự kiện thông báo qua **Kafka**, cache tiến trình thi qua **Redis**, pipeline log quan sát qua **ELK**.

---

## Team Members - Team 3


| Tên | Mã sinh viên | Nhiệm vụ |
|------|------------|-----------------|
| **Trần Đức Chính** | B22DCCN115 | - Phân tích và thiết kế kiến trúc hệ thống<br>- Thiết kế cơ sở dữ liệu (Database Design)<br>- Lựa chọn công nghệ phù hợp<br>- Triển khai hệ thống hạ tầng: Kafka, Redis, Elasticsearch, Kibana, Logstash<br>- Phát triển **Notification Service** và **History Service** |
| **Nguyễn Thị Ngân** | B22DCCN582 | - Phát triển **Question Service**, **Exam Service**, **JoinExam Service**<br>- Xây dựng **Frontend** cho hệ thống<br>- Viết **API Documentation**<br>- Tham gia viết báo cáo |
| **Nguyễn Thị Như Quỳnh** | B22DCCN678 | - Triển khai hệ thống bằng **Docker**<br>- Cấu hình **OpenFeign** và **Eureka Server**<br>- Phát triển **Auth Service**, **Student Service**, **API Gateway**<br>- Tham gia viết báo cáo |

---

## Business Process

| Khía cạnh | Mô tả |
|-----------|--------|
| **Domain** | Giáo dục / đánh giá trực tuyến — thi trắc nghiệm trên web |
| **Quy trình** | Sinh viên truy cập → xác thực → vào bài thi trong khung giờ → nhận câu hỏi → nộp bài đúng hạn → hệ thống chấm, lưu kết quả → email thông báo (bất đồng bộ) |
| **Tác nhân** | **Sinh viên** (người dùng); **Hệ thống** (tập dịch vụ); **Giáo viên/quản trị** (ngầm định: chuẩn bị dữ liệu — ngoài phạm vi chi tiết luồng chính) |
| **Phạm vi** | Một phiên làm bài: xác thực → kiểm tra thời gian → lấy đề → nộp → chấm/lưu lịch sử → thông báo. Không mở rộng LMS đầy đủ, thanh toán, quản trị toàn trường |

Chi tiết phân tích, mô hình dịch vụ và ma trận tích hợp: [docs/analysis-and-design.md](docs/analysis-and-design.md) 

Phương án DDD tùy chọn: [docs/analysis-and-design-ddd.md](docs/analysis-and-design-ddd.md)

---

## Architecture
```
mid-project-582678115/
├── README.md
├── docker-compose.yml
├── docs
│       ├── analysis-and-design.md
│       ├── api-specs
│       │       ├── auth-service.yaml
│       │       ├── exam-service.yaml
│       │       ├── history-service.yaml
│       │       ├── join-exam-service.yaml
│       │       ├── notification-service.yaml
│       │       ├── question-service.yaml
│       │       └── student-service.yaml
│       ├── architecture.md
│       └── asset
│           ├── exam_service_associate.png
│           ├── exam_service_candidate.png
│           ├── high_level_design_architecture.png
│           ├── history_service_associate.png
│           ├── history_service_candidate.png
│           ├── luu_do.png
│           ├── microservice_candidate.png
│           ├── question_service_associate.png
│           ├── question_service_candidate.png
│           ├── sequence_diagram.png
│           ├── service_composition.png
│           ├── service_composition_candidates.png
│           ├── student_service_associate.png
│           ├── student_service_candidate.png
│           ├── task_service.png
│           ├── task_service_associate.png
│           └── utility_service.png
├── elasticsearch
│       ├── README.md
│       └── docker-compose.yml
├── eureka-server
│       ├── Dockerfile
│       ├── README.md
│       ├── src
├── frontend
│       ├── Dockerfile
│       ├── README.md
│       ├── docker-compose.yml
│       ├── package-lock.json
│       ├── package.json
│       ├── public
│       └── src
├── gateway
│       ├── Dockerfile
│       ├── README.md
│       ├── src
│       └── target
├── kafka
│       ├── README.md
│       └── docker-compose.yml
├── kibana
│       ├── README.md
│       └── docker-compose.yml
├── logstash
│       ├── README.md
│       ├── config
│       │       └── logstash.yml
│       └── pipeline
│           └── logstash.conf
├── redis
│       ├── README.md
│       ├── config
│       │       └── redis.conf
│       └── docker-compose.yaml
├── scripts
│       └── init.sql
└── services
    ├── auth-service
    │       ├── Dockerfile
    │       ├── README.md
    │       ├── src
    ├── exam-join-service
    │       ├── Dockerfile
    │       ├── README.md
    │       ├── src
    ├── exam-service
    │       ├── Dockerfile
    │       ├── README.md
    │       ├── src
    ├── history-service
    │       ├── Dockerfile
    │       ├── README.md
    │       ├── src
    ├── notification-service
    │       ├── Dockerfile
    │       ├── README.md
    │       ├── src
    ├── question-service
    │       ├── Dockerfile
    │       ├── README.md
    │       ├── src
    └── student-service
        ├── Dockerfile
        ├── README.md
        ├── src

```

```mermaid
flowchart LR
    U[Người dùng] --> FE[Frontend :3000]
    FE --> GW[Gateway :8080]
    GW --> AU[Auth :8081]
    GW --> ST[Student :8082]
    GW --> EX[Exam :8083]
    GW --> QU[Question :8084]
    GW --> JN[Exam Join :8086]
    JN --> AU
    JN --> ST
    JN --> EX
    JN --> QU
    JN --> HI[History :8087]
    AU --> KF[Kafka]
    JN --> KF
    KF --> NT[Notification :8085]
```


| Component | Responsibility | Tech Stack | Port (host) |
|-----------|----------------|------------|-------------|
| **Frontend** | Giao diện sinh viên; chỉ gọi API Gateway | React (CRA), React Router | 3000 |
| **Gateway** | Định tuyến HTTP, rewrite path tới REST từng service | Spring Cloud Gateway (Spring Boot 3) | 8080 |
| **Eureka Server** | Service registry / discovery nội bộ | Spring Cloud Netflix Eureka | 8761 |
| **Auth Service** | Đăng nhập, JWT; publish sự kiện Kafka | Spring Boot 3, JPA, Spring Kafka, OpenAPI | 8081 |
| **Student Service** | Hồ sơ sinh viên | Spring Boot 3, JPA | 8082 |
| **Exam Service** | Quản lý bài thi, khung thời gian | Spring Boot 3, JPA | 8083 |
| **Question Service** | Câu hỏi, lựa chọn, đáp án theo bài thi | Spring Boot 3, JPA | 8084 |
| **Notification Service** | Consume Kafka; gửi email | Spring Boot 3, Kafka, OpenFeign | 8085 |
| **Exam Join Service** | Điều phối tham gia / nộp bài / chấm; Feign, Redis, Kafka | Spring Boot 3, OpenFeign, Redisson, Kafka | 8086 |
| **History Service** | Lịch sử làm bài, câu trả lời, điểm | Spring Boot 3, JPA | 8087 |
| **MySQL (`nhom3_mysql`)** | Persistence; mỗi service một schema | MySQL 8 | 3306 |
| **Kafka + ZooKeeper** | Message broker (thông báo) | Confluent images | 9094, 2181 |
| **Redis** | Cache tiến trình (exam-join) | Redis | 6379 |
| **Elasticsearch / Logstash / Kibana** | Thu thập, xử lý, hiển thị log | Elastic Stack 8 | 9200 / 5044, 9600 / 5601 |

> **Tài liệu đầy đủ:** [docs/architecture.md](docs/architecture.md) · [docs/analysis-and-design.md](docs/analysis-and-design.md)

---

## Getting Started

### Điều kiện

- [Docker Desktop](https://docs.docker.com/get-docker/) (kèm Docker Compose V2)
- [Git](https://git-scm.com/)
- RAM khuyến nghị **≥ 8 GB** (nhiều container: MySQL, Kafka, Elasticsearch, Kibana, …)

### Clone và khởi tạo môi trường

```bash
git clone https://github.com/jnp2018/mid-project-582678115.git
cd mid-project-582678115
```

Tạo file `.env` (một trong hai cách):

```bash
cp .env.example .env
```

hoặc:

```bash
bash scripts/init.sh
```

`scripts/init.sh` sẽ copy `.env` nếu chưa có, kiểm tra Docker/Compose và chạy `docker compose build`.

**Ghi chú:** Phần lớn cấu hình chạy thật (DB, Eureka, Kafka, URI giữa các service) được khai báo trong **`docker-compose.yml`**. File `.env` / `.env.example` chủ yếu phục vụ tên project Compose và biến mẫu; chỉnh sửa khi giảng viên hoặc môi trường triển khai yêu cầu — **không commit secret** (API mail, mật khẩu DB, …).

### Build và chạy

Chạy nổi (log trực tiếp trong terminal):

```bash
docker compose up --build
```

Chạy nền:

```bash
docker compose up --build -d
```

Lần đầu thường mất **vài phút đến hơn mười phút** (pull image, Maven build từng service). Đợi các service phụ thuộc MySQL/Eureka/Kafka chuyển sang trạng thái **healthy** trước khi test API.

Kiểm tra trạng thái container:

```bash
docker compose ps
```

### Verify

**Giao diện & dashboard**

| Thành phần | URL |
|------------|-----|
| Frontend (React) | http://localhost:3000 |
| API Gateway | http://localhost:8080 |
| Eureka | http://localhost:8761 |
| Kibana | http://localhost:5601 |
| Elasticsearch | http://localhost:9200 |

**Health (theo `healthcheck` trong `docker-compose.yml` — Spring Boot Actuator)**

Sau khi container đã *healthy*, có thể gọi:

```bash
# API Gateway
curl -s http://localhost:8080/actuator/health

# Eureka Server
curl -s http://localhost:8761/actuator/health

# Auth Service
curl -s http://localhost:8081/actuator/health

# Student Service
curl -s http://localhost:8082/actuator/health

# Exam Service
curl -s http://localhost:8083/actuator/health

# Question Service
curl -s http://localhost:8084/actuator/health

# Notification Service
curl -s http://localhost:8085/actuator/health

# Exam Join Service
curl -s http://localhost:8086/actuator/health

# History Service
curl -s http://localhost:8087/actuator/health
```

Phản hồi mong đợi dạng JSON trạng thái `UP` (chi tiết tùy cấu hình Actuator). Nếu gặp **404**, service đó có thể chưa khai báo `spring-boot-starter-actuator` — khi đó cần bổ sung dependency/cấu hình cho khớp `healthcheck` trong Compose, hoặc kiểm tra log: `docker compose logs <tên-service>`.

**Cổng hạ tầng (tham khảo)** — không bắt buộc curl health từ README:

| Thành phần | Port (host) |
|------------|-------------|
| MySQL (`nhom3_mysql`) | 3306 |
| Redis | 6379 |
| ZooKeeper | 2181 |
| Kafka | 9094 |
| Logstash | 5044, 5500, 9600 |

**Swagger UI (SpringDoc — mỗi service backend)**  
Mặc định SpringDoc 2.x: `http://localhost:<port>/swagger-ui/index.html` (ví dụ Auth: `http://localhost:8081/swagger-ui/index.html`; Student: `8082`; Exam: `8083`; Question: `8084`; Notification: `8085`; Exam Join: `8086`; History: `8087`). Gateway không nhất thiết có Swagger tập trung.

### Dừng stack

```bash
docker compose down
```

Xóa luôn volume (mất dữ liệu MySQL/Redis/ES):

```bash
docker compose down -v
```

### Make (tùy chọn)

```bash
make help       # Danh sách target
make init       # Tạo .env nếu thiếu + docker compose build
make up         # docker compose up --build
make up-d       # Chạy nền (-d)
make down       # Dừng stack
make logs       # Theo dõi log toàn stack
make status     # docker compose ps
make restart    # Khởi động lại
make clean      # down -v, xóa image — dùng cẩn thận
```

---

## API Documentation

| Dịch vụ | OpenAPI |
|---------|---------|
| Auth Service | [docs/api-specs/auth-service.yaml](docs/api-specs/auth-service.yaml) |
| Student Service | [docs/api-specs/student-service.yaml](docs/api-specs/student-service.yaml) |
| Exam Service | [docs/api-specs/exam-service.yaml](docs/api-specs/exam-service.yaml) |
| Question Service | [docs/api-specs/question-service.yaml](docs/api-specs/question-service.yaml) |
| Exam Join Service | [docs/api-specs/join-exam-service.yaml](docs/api-specs/join-exam-service.yaml) |
| History Service | [docs/api-specs/history-service.yaml](docs/api-specs/history-service.yaml) |
| Notification Service | [docs/api-specs/notification-service.yaml](docs/api-specs/notification-service.yaml) |

Gateway không có spec riêng trong `docs/api-specs/` — định tuyến mô tả trong [docs/architecture.md](docs/architecture.md) và cấu hình `gateway`.

---


