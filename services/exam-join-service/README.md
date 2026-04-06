# Exam Join Service

## Overview
`ExamJoinService` là task service trung tâm, điều phối toàn bộ quy trình nghiệp vụ cho phép sinh viên tham gia, làm bài và nộp bài thi trắc nghiệm. Nó đóng vai trò là điều phối viên, gọi đến các microservice và entity service khác (`AuthService`, `ExamService`, `QuestionService`, `StudentService`, `HistoryService`, `NotificationService`) để hoàn thành các bước của quy trình. Service này được xây dựng bằng **Spring Boot (Java)**.

## Setup
- Được xây dựng bằng Dockerfile trong thư mục này.
- Mã nguồn nằm trong thư mục `src/`.
- Database: MySQL (schema: `join_exam_service_db`), Redis
- Port: 8086

## Development
- Tài liệu API được định nghĩa trong `docs/api-specs/exam-join-service.yaml`.
- Chạy cục bộ thông qua `docker-compose up --build exam-join-service` từ thư mục gốc.
- Đảm bảo Eureka Server, Kafka, MySQL và Redis, ELK đã được khởi động.

## Build
```bash
# Build từ thư mục gốc
docker-compose build exam-join-service
```

## Endpoints
- Base URL: `http://localhost:8086/`
- Các API chính:
    *   **`POST /join/{examId}`**
        *   **Mô tả:** Khởi tạo quy trình tham gia một bài thi cụ thể cho sinh viên. Service sẽ thực hiện xác thực (gọi `AuthService`), kiểm tra điều kiện bài thi (gọi `ExamService`), lấy câu hỏi (gọi `QuestionService`), và gửi thông báo bắt đầu (gọi `NotificationService`).
        *   **Path Variable:** `examId` (ID của bài thi muốn tham gia).
        *   **Request Header:** `uniqueRequestId` (Một ID duy nhất do client tạo để theo dõi yêu cầu này).
        *   **Request Body:** `LoginRequest` (Chứa thông tin `username` và `password` để xác thực).
        *   **Response:** `ExamResponse`.
    *   **`POST /submit/{examId}`**
        *   **Mô tả:** Xử lý việc nộp bài của sinh viên cho một bài thi cụ thể đang diễn ra. Service sẽ kiểm tra thời gian nộp bài, điều phối việc lấy đáp án (từ `QuestionService`), thực hiện logic tính toán điểm số, lưu kết quả (qua `HistoryService`), và gửi thông báo hoàn thành (qua `NotificationService`).
        *   **Path Variable:** `examId` (ID của bài thi đang được nộp).
        *   **Request Header:** `uniqueRequestId` (ID duy nhất của yêu cầu, nên khớp với ID đã dùng khi `/join`).
        *   **Request Body:** `ScoringRequest` (Chứa các câu trả lời của sinh viên).
        *   **Response:** `HistoryResponse` (Thông tin về kết quả bài làm đã được lưu).

    *   **`GET /status/{requestId}`**
        *   **Mô tả:** Truy vấn trạng thái của một yêu cầu tham gia hoặc nộp bài dựa trên `uniqueRequestId
        *   **Path Variable:** `requestId` (Chính là `uniqueRequestId` đã được cung cấp trước đó).
        *   **Response:** `String` (Mô tả trạng thái hiện tại của yêu cầu).
        
## Kafka Topics
Service gửi message đến Kafka topics `notification-kafka-topic` để request gửi email.

## Dependencies
- **Eureka Server**: Đăng ký service
- **MySQL**: Lưu trữ dữ liệu
- **Kafka:** Gửi message bất đồng bộ đến các service khác
- **Redis:** Lưu trữ tạm thời thông tin trạng thái xử lý của task service.
- **ELK:** Ghi log và theo dõi hoạt động của service