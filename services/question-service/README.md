# Question Service

## Overview
`QuestionService` là một entity service chịu trách nhiệm quản lý các câu hỏi và đáp án liên quan đến các bài thi. Điều này bao gồm việc tạo mới câu hỏi, truy vấn câu hỏi theo ID hoặc theo bài thi, và truy vấn đáp án cho một bài thi cụ thể. Service này được xây dựng bằng **Spring Boot (Java)**.

## Setup
- Được xây dựng bằng Dockerfile trong thư mục này.
- Mã nguồn nằm trong thư mục `src/`.
- Database: MySQL (schema: `question_service_db`)
- Port: 8084

## Development
- Tài liệu API được định nghĩa trong `docs/api-specs/question-service.yaml`.
- Chạy cục bộ thông qua `docker-compose up --build question-service` từ thư mục gốc.
- Đảm bảo Eureka Server và MySQL đã được khởi động.

## Build
```bash
# Build từ thư mục gốc
docker-compose build question-service
```

## Endpoints
- Base URL: `http://localhost:8084/`
- Các API chính:
  * **`POST /`**
    *   **Mô tả:** Tạo một câu hỏi mới trong hệ thống.
    *   **Request Body:** `QuestionCreateRequest` (chứa nội dung câu hỏi, các lựa chọn, đáp án đúng.).
    *   **Response:** `QuestionResponse` (thông tin câu hỏi vừa được tạo).

  *   **`GET /{id}`**
      *   **Mô tả:** Lấy thông tin chi tiết của một câu hỏi dựa trên ID của nó.
      *   **Path Variable:** `id` (ID của câu hỏi).
      *   **Response:** `QuestionResponse` (thông tin chi tiết của câu hỏi).

  *   **`GET /exams/{examId}`**
      *   **Mô tả:** Lấy danh sách tất cả các câu hỏi thuộc về một bài kiểm tra cụ thể (dựa trên `examId`).
      *   **Path Variable:** `examId` (ID của bài thi).
      *   **Response:** `List<QuestionResponse>` (danh sách các câu hỏi).

  *   **`GET /answers/{examId}`**
      *   **Mô tả:** Lấy danh sách các đáp án đúng cho một bài thi cụ thể (dựa trên `examId`).
      *   **Path Variable:** `examId` (ID của bài thi).
      *   **Response:** `List<AnswerResponse>` (danh sách các đáp án).

## Dependencies
- **Eureka Server**: Đăng ký service
- **MySQL**: Lưu trữ dữ liệu
