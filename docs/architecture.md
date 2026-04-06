# System Architecture

> This document is completed **after** [Analysis and Design](analysis-and-design.md).
> Based on the Service Candidates and Non-Functional Requirements identified there, select appropriate architecture patterns and design the deployment architecture.

**References:**
1. *Service-Oriented Architecture: Analysis and Design for Services and Microservices* — Thomas Erl (2nd Edition)
2. *Microservices Patterns: With Examples in Java* — Chris Richardson
3. *Bài tập — Phát triển phần mềm hướng dịch vụ* — Hung Dang (available in Vietnamese)

---

## 1. Pattern Selection

Select patterns based on business/technical justifications from your analysis.

| Pattern                     | Đã chọn? | Lý do nghiệp vụ / kỹ thuật |
|----------------------------|----------|----------------------------|
| **API Gateway**            | Có       | Spring Cloud Gateway (cổng 8080) là điểm vào thống nhất cho frontend: định tuyến theo path (`/auth/**`, `/students/**`, `/exams/**`, `/questions/**`, `/join-exam/**`), rewrite path sang API nội bộ từng service. Giúp client chỉ cần biết một endpoint duy nhất, ẩn chi tiết hệ thống phía sau và dễ quản lý. |
| **Database per Service**   | Có       | Mỗi service có schema/database MySQL riêng (auth_service_db, student_service_db, exam_service_db, question_service_db, join_exam_service_db, notification_service_db, history_service_db). Đảm bảo tách biệt dữ liệu và giảm phụ thuộc giữa các service. |
| **Shared Database**        | Không    | Không có nhiều service cùng truy cập một schema/database chung. Dù dùng chung một container MySQL (`nhom3_mysql`), nhưng mỗi service có DB riêng → không phải pattern Shared Database (tránh coupling cao). |
| **Saga**                  | Không    | Chưa triển khai orchestration/choreography để xử lý transaction phân tán có bù trừ. Hiện tại giao tiếp qua REST (Feign) và Kafka, chưa có state machine saga. |
| **Event-driven / MQ**      | Có       | Apache Kafka được dùng để gửi/nhận sự kiện (ví dụ: auth-service, exam-join-service publish; notification-service consume qua `@KafkaListener` để gửi email). Giảm coupling, phù hợp luồng bất đồng bộ. |
| **CQRS**                  | Không    | Không tách command/query model, không sử dụng event sourcing. Các service vẫn CRUD qua JPA truyền thống. |
| **Circuit Breaker**        | Không    | Chưa sử dụng Resilience4j/Hystrix để xử lý lỗi khi gọi liên service (fallback, retry, timeout). |
| **Service Discovery**      | Có       | Netflix Eureka (port 8761): các service đăng ký và được gọi qua OpenFeign theo tên service → hỗ trợ client-side discovery, scale linh hoạt. |
| **Other**                  | Có       | - OpenFeign: gọi REST giữa các service<br>- Redis (Redisson): caching trong exam-join-service<br>- ELK Stack: logging tập trung (Elasticsearch, Logstash, Kibana)<br>- ZooKeeper: đi kèm Kafka trong docker-compose |

> Reference: *Microservices Patterns* — Chris Richardson, chapters on decomposition, data management, and communication patterns.

---

## 2. System Components

| Component        | Responsibility                                  | Tech Stack                  | Port  |
|------------------|--------------------------------------------------|-----------------------------|-------|
| **Frontend**     | Giao diện người dùng                            | ReactJS                     | 3000  |
| **Gateway**      | API Gateway, routing request                    | Spring Cloud Gateway        | 8080  |
| **Auth Service** | Xác thực, đăng nhập, JWT                        | Spring Boot                 | 8081  |
| **Student Service** | Quản lý thông tin sinh viên                 | Spring Boot                 | 8082  |
| **Exam Service** | Quản lý kỳ thi                                  | Spring Boot                 | 8083  |
| **Question Service** | Quản lý câu hỏi                           | Spring Boot                 | 8084  |
| **Join Exam Service** | Xử lý tham gia thi, cache                 | Spring Boot + Redis         | 8086  |
| **Notification Service** | Gửi email, xử lý Kafka               | Spring Boot + Kafka         | 8087  |
| **History Service** | Lưu lịch sử thi                            | Spring Boot                 | 8088  |
| **Database (MySQL)** | Lưu trữ dữ liệu                         | MySQL (Docker)              | 3306  |
| **Redis**        | Cache dữ liệu                                  | Redis                       | 6379  |
| **Kafka**        | Message broker                                 | Apache Kafka                | 9092  |
| **Eureka Server**| Service registry & discovery                   | Spring Cloud Netflix Eureka | 8761  |
| **ELK Stack**    | Logging & monitoring                           | Elasticsearch, Logstash, Kibana | 9200 / 5601 |

---

## 3. Communication

### Inter-service Communication Matrix

Bảng dưới đây mô tả các tương tác chính giữa các thành phần trong hệ thống.

| From ↓ To →          | Gateway        | Auth           | Student        | Exam           | Question       | Exam Join      | History        | Notification   | MySQL (DB) | Kafka (MQ) | Redis (Cache) |
|----------------------|----------------|----------------|----------------|----------------|----------------|----------------|----------------|----------------|------------|------------|---------------|
| **Frontend**         | `HTTP`         |                |                |                |                |                |                |                |            |            |               |
| **Gateway**          |                | `REST`         | `REST`         | `REST`         | `REST`         | `REST`         |                |                |            |            |               |
| **Auth Service**     |                |                | `REST (Feign)` |                |                |                |                |                | `JDBC`     | `Event`    |               |
| **Student Service**  |                |                |                |                |                |                |                |                | `JDBC`     |            |               |
| **Exam Service**     |                |                |                |                |                |                |                |                | `JDBC`     |            |               |
| **Question Service** |                |                |                |                |                |                |                |                | `JDBC`     |            |               |
| **Exam Join Service**|                | `REST (Feign)` | `REST (Feign)` | `REST (Feign)` | `REST (Feign)` |                | `REST (Feign)` |                |            | `Event`    | `RMap`        |
| **History Service**  |                |                |                |                |                |                |                |                | `JDBC`     |            |               |
| **Notification Service**|             |                |                |                |                |                |                |                |            | `Event`    |               |

**Chú thích:**
- **HTTP**: Giao tiếp chuẩn từ client.
- **REST**: Giao tiếp đồng bộ giữa các service, chủ yếu qua API Gateway.
- **REST (Feign)**: Giao tiếp đồng bộ trực tiếp giữa các service nội bộ.
- **JDBC**: Giao tiếp với cơ sở dữ liệu MySQL.
- **Event**: Giao tiếp bất đồng bộ qua message broker Kafka.
- **RMap**: Giao tiếp với Redis cache (sử dụng Redisson Map).

---

## 4. Architecture Diagram

Sơ đồ kiến trúc tổng quan của hệ thống, thể hiện luồng tương tác chính từ người dùng đến các microservice và hạ tầng phụ trợ.

![High-level architecture diagram](asset/high_level_design_architecture.png)

**1. Quy trình bắt đầu bài thi:**
*   **Input từ Client:** `Username`, `Password`, `Exam ID`.
*   **Luồng:**
    1.  Client gửi (`Username`, `Password`, `Exam ID`) -> **API Gateway**.
    2.  API Gateway định tuyến (`Username`, `Password`, `Exam ID`) -> **JoinExamService**.
    3.  **JoinExamService** lưu tạm (`Trạng thái xử lý hiện tại`) vào **Redis** (dùng `uniqueRequestId`).
    4.  **JoinExamService** gửi đồng bộ (`Username`, `Password`) -> **AuthService**.
    5.  **AuthService** truy vấn (`Auth DB` - MySQL) để xác thực.
    6.  **AuthService** trả về (`Kết quả xác thực`, `User ID` nếu thành công) -> **JoinExamService**.
    7.  Nếu xác thực thành công, **JoinExamService** tiếp tục:
        *   Lưu tạm (`Trạng thái xử lý`) vào **Redis**.
        *   Gửi đồng bộ (`Exam ID`) -> **ExamService**.
        *   **ExamService** truy vấn (`Exam DB` - MySQL) lấy (`Thông tin bài thi`, `Config thời gian`).
        *   **ExamService** trả về (`ExamResponse` chứa `Config`) -> **JoinExamService**.
        *   **JoinExamService** kiểm tra (`Thời gian hiện tại`) với (`Config thời gian`).
        *   Nếu thời gian hợp lệ:
            *   Lưu tạm (`Trạng thái xử lý`) vào **Redis**.
            *   Gửi đồng bộ (`User ID`) -> **StudentService**.
            *   **StudentService** truy vấn (`Student DB` - MySQL) lấy (`Thông tin sinh viên` bao gồm `Email`).
            *   **StudentService** trả về (`StudentResponse` chứa `Email`) -> **JoinExamService**.
            *   **JoinExamService** tạo (`NotificationEvent` thông báo bắt đầu).
            *   **JoinExamService** publish (`NotificationEvent`) -> **Kafka Topic (`notification-kafka-topic`)**.
            *   **NotificationService** lắng nghe topic Kafka, consume (`NotificationEvent`), và gửi email (`Thông báo bắt đầu bài thi`) đến địa chỉ email nhận được.
            *   Lưu tạm (`Trạng thái xử lý`) vào **Redis**.
            *   Gửi đồng bộ (`Exam ID`) -> **QuestionService**.
            *   **QuestionService** truy vấn (`Question DB` - MySQL) lấy (`Danh sách câu hỏi` - chỉ nội dung).
            *   **QuestionService** trả về (`List<QuestionResponse>`) -> **JoinExamService**.
            *   **JoinExamService** bổ sung (`Danh sách câu hỏi`) vào `ExamResponse` đã lấy trước đó.
            *   **JoinExamService** trả về (`ExamResponse` hoàn chỉnh chứa câu hỏi) -> **API Gateway** -> Client.
    8.  Nếu xác thực hoặc kiểm tra thời gian thất bại, **JoinExamService** ném Exception, được xử lý bởi API Gateway trả về (`Thông báo lỗi UI`) -> Client.

**2. Quy trình nộp bài & chấm điểm:**
*   **Input từ Client:** `Exam ID`, `Username`, `Danh sách câu trả lời của sinh viên` (Map<Question ID, Answer Label>).
*   **Luồng:**
    1.  Client gửi (`Exam ID`, `Username`, `Danh sách câu trả lời`) -> **API Gateway**.
    2.  API Gateway định tuyến (`Exam ID`, `Username`, `Danh sách câu trả lời`, `uniqueRequestId`) -> **JoinExamService**.
    3.  **JoinExamService** lưu tạm (`Trạng thái xử lý hiện tại`) vào **Redis** (dùng `uniqueRequestId`).
    4.  **JoinExamService** gửi đồng bộ (`Exam ID`) -> **ExamService** để lấy lại (`Config thời gian bài thi`). ExamService truy vấn (`Exam DB` - MySQL).
    5.  **ExamService** trả về (`ExamConfigResponse`) -> **JoinExamService**.
    6.  **JoinExamService** kiểm tra (`Thời gian nộp bài hiện tại`) với (`Config thời gian kết thúc bài thi`).
    7.  Nếu thời gian hợp lệ:
        *   Lưu tạm (`Trạng thái xử lý`) vào **Redis**.
        *   Gửi đồng bộ (`Exam ID`) -> **QuestionService**.
        *   **QuestionService** truy vấn (`Question DB` - MySQL) lấy (`Danh sách đáp án đúng`).
        *   **QuestionService** trả về (`List<AnswerResponse>`) -> **JoinExamService**.
        *   Lưu tạm (`Trạng thái xử lý`) vào **Redis**.
        *   Gửi đồng bộ (`Username`, `Exam ID`) -> **HistoryService** (endpoint `createHistory`).
        *   **HistoryService** truy vấn/lưu (`History DB` - MySQL) tạo bản ghi lịch sử thi.
        *   **HistoryService** trả về (`HistoryResponse` chứa `History ID`) -> **JoinExamService**.
        *   Lưu tạm (`Trạng thái xử lý`) vào **Redis**.
        *   **JoinExamService** lặp qua từng câu trả lời của sinh viên:
            *   So sánh câu trả lời sinh viên với `Danh sách đáp án đúng`.
            *   Tính toán điểm cho câu đó (`isCorrect`).
            *   Tạo (`SaveAnswerRequest` chứa Question ID, Choice ID của đáp án đúng, và isCorrect).
            *   Gửi đồng bộ (`SaveAnswerRequest`, `History ID`) -> **HistoryService** (endpoint `updateHistory`).
            *   **HistoryService** truy vấn/lưu (`History DB` - MySQL) bản ghi câu trả lời chi tiết.
            *   **HistoryService** trả về (`HistoryResponse` cập nhật) -> **JoinExamService** .
            *   Lưu tạm (`Trạng thái xử lý`) vào **Redis**.
        *   **JoinExamService** tính toán (`Điểm số cuối cùng`).
        *   Lưu tạm (`Trạng thái xử lý` - chứa điểm) vào **Redis**.
        *   Lưu tạm (`Trạng thái xử lý`) vào **Redis**.
        *   Gửi đồng bộ (`Username`) -> **StudentService** (endpoint `findEmail`).
        *   **StudentService** truy vấn (`Student DB` - MySQL) lấy (`Email sinh viên`).
        *   **StudentService** trả về (`Email`) -> **JoinExamService**.
        *   Lưu tạm (`Trạng thái xử lý`) vào **Redis**.
        *   **JoinExamService** tạo (`NotificationEvent` thông báo kết quả).
        *   **JoinExamService** publish (`NotificationEvent`) -> **Kafka Topic (`notification-kafka-topic`)**.
        *   **NotificationService** lắng nghe topic Kafka, consume (`NotificationEvent`), và gửi email (`Thông báo kết quả thi`) đến địa chỉ email nhận được.
        *   Lưu tạm (`Trạng thái xử lý`) vào **Redis**.
        *   **JoinExamService** trả về (`Điểm số cuối cùng`) -> **API Gateway** -> Client.
    8.  Nếu thời gian nộp bài không hợp lệ, **JoinExamService** trả về (`0`) và lưu (`Trạng thái lỗi`) vào **Redis**.

**3. Luồng Tra cứu Trạng thái (Hàm `status`):**

*   **Input từ Client:** `Request ID`.
*   **Luồng:**
    1.  Client gửi (`Request ID`) -> **API Gateway**.
    2.  API Gateway định tuyến (`Request ID`) -> **JoinExamService** (endpoint `status`).
    3.  **JoinExamService** đọc (`Trạng thái xử lý`) từ **Redis** bằng `Request ID`.
    4.  **JoinExamService** trả về (`Trạng thái xử lý`) -> **API Gateway** -> Client.

**4. Luồng Logging & Giám sát:**

*   **Dữ liệu:** `Log events` (thông tin, lỗi, cảnh báo) từ *tất cả* các Microservice (bao gồm JoinExamService).
*   **Luồng (Không hiển thị trực tiếp trong code snippet nhưng là một phần của hệ thống):**
    1.  Các Microservice (sử dụng Log4j như trong JoinExamService) đẩy (`Log events`) (thường thông qua cấu hình hoặc agent) -> **Kafka Topic (`application-logs`)**.
    2.  **Logstash** consume (`Log events`) từ Kafka, xử lý, và đẩy -> **Elasticsearch**.
    3.  **Kibana** truy vấn **Elasticsearch** để hiển thị, tìm kiếm, và phân tích (`Log events`).

---

## 5. Deployment

- **Containerization**: Tất cả các thành phần của hệ thống, từ microservice Spring Boot, frontend React cho đến các thành phần hạ tầng (MySQL, Kafka, Redis, ELK), đều được đóng gói thành các **Docker container**.
- **Orchestration**: **Docker Compose** được sử dụng để định nghĩa và điều phối toàn bộ các container này. File `docker-compose.yml` là "bản thiết kế" tổng thể, khai báo các service, mạng (network), volume, và các phụ thuộc giữa chúng.
- **Single Command Deployment**: Toàn bộ hệ thống có thể được build và khởi chạy chỉ bằng một lệnh duy nhất: `docker compose up --build`.
- **Configuration Management**: Cấu hình cho các môi trường khác nhau (local, testing, production) được quản lý thông qua các biến môi trường, được định nghĩa trong file `.env` và được nạp vào các container bởi Docker Compose. Điều này giúp tách biệt cấu hình khỏi mã nguồn.
