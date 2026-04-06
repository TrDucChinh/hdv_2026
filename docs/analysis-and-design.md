# Analysis and Design — Business Process Automation Solution

**Goal:** Phân tích một quy trình nghiệp vụ cụ thể và thiết kế giải pháp tự động hóa theo hướng dịch vụ (SOA/Microservices).

**Scope:** Bài tập 4–6 tuần — tập trung **một** quy trình nghiệp vụ: **Sinh viên tham gia và hoàn thành bài thi trắc nghiệm trực tuyến (QuizNow)**, không mô tả toàn bộ hệ sinh thái giáo dục.

**Phương án khác (DDD / Event Storming):** [`analysis-and-design-ddd.md`](analysis-and-design-ddd.md) — nhóm chỉ nên chọn **một** tài liệu phân tích chính cho bài nộp.

**References:**

1. *Service-Oriented Architecture: Analysis and Design for Services and Microservices* — Thomas Erl (2nd Edition)
2. *Microservices Patterns: With Examples in Java* — Chris Richardson
3. *Bài tập — Phát triển phần mềm hướng dịch vụ* — Hung Dang (available in Vietnamese)

---

## Danh sách toàn bộ service & thành phần triển khai (QuizNow)

| # | Tên (Docker Compose / thư mục) | Vai trò | Cổng (host) | OpenAPI / Ghi chú |
|---|------------------------------|---------|-------------|-------------------|
| 1 | **frontend** | Giao diện React; chỉ gọi API Gateway | 3000 | — |
| 2 | **gateway** | Spring Cloud Gateway — định tuyến, rewrite path | 8080 | Không có trong `docs/api-specs/` |
| 3 | **eureka-server** | Service registry (Netflix Eureka) | 8761 | Không có REST nghiệp vụ domain |
| 4 | **auth-service** | Xác thực, JWT, đăng ký | 8081 | `docs/api-specs/auth-service.yaml` |
| 5 | **student-service** | Hồ sơ sinh viên | 8082 | `docs/api-specs/student-service.yaml` |
| 6 | **exam-service** | Quản lý bài thi, cấu hình thời gian | 8083 | `docs/api-specs/exam-service.yaml` |
| 7 | **question-service** | Câu hỏi, đáp án theo exam | 8084 | `docs/api-specs/question-service.yaml` |
| 8 | **notification-service** | Email (REST + Kafka consumer) | 8085 | `docs/api-specs/notification-service.yaml` |
| 9 | **exam-join-service** | Task service điều phối thi | 8086 | `docs/api-specs/join-exam-service.yaml` |
| 10 | **history-service** | Lịch sử làm bài, chấm điểm | 8087 | `docs/api-specs/history-service.yaml` |
| 11 | **nhom3_mysql** | MySQL — mỗi service một schema | 3306 | Persistence |
| 12 | **kafka** (+ **zookeeper**) | Message broker thông báo | 9094, 2181 | — |
| 13 | **redis** | Cache tiến trình (exam-join) | 6379 | — |
| 14 | **elasticsearch**, **logstash**, **kibana** | ELK — log / quan sát | 9200, 5044…, 5601 | Hỗ trợ vận hành |

**Tóm lược:** **7 microservice nghiệp vụ** + **gateway** + **Eureka** + **frontend** + hạ tầng (MySQL, Kafka/ZK, Redis, ELK).

---

## Part 1 — Analysis Preparation

### 1.1 Business Process Definition

| Trường | Nội dung |
|--------|----------|
| **Domain** | Giáo dục / đánh giá trực tuyến — thi trắc nghiệm trên web |
| **Business Process** | Quy trình từ lúc sinh viên truy cập hệ thống, đăng nhập, vào làm bài trong khung giờ cho phép, nhận câu hỏi, nộp bài, hệ thống chấm điểm và lưu kết quả, đồng thời gửi email thông báo (bắt đầu làm bài / kết quả) |
| **Actors** | **Sinh viên** (người dùng cuối); **Hệ thống** (tập hợp dịch vụ phần mềm); **Giáo viên/quản trị** (ngầm định: chuẩn bị dữ liệu bài thi, sinh viên, đáp án — ngoài phạm vi chi tiết luồng chính) |
| **Scope** | Một phiên làm bài: xác thực → kiểm tra thời gian → lấy đề → nộp bài trong hạn → chấm và lưu lịch sử → thông báo. Không mở rộng sang quản trị toàn trường, thanh toán, hay LMS đầy đủ. |

#### Process Diagram

Sơ đồ luồng nghiệp vụ tổng quan (tham chiếu tài liệu hình ảnh nhóm):

![Lưu đồ quy trình nghiệp vụ](asset/luu_do.png)

> *Hướng dẫn:* Có thể bổ sung BPMN (draw.io, Camunda Modeler) vào `docs/asset/` nếu giảng viên yêu cầu định dạng cụ thể.

---

### 1.2 Existing Automation Systems

Dự án là **greenfield** trong phạm vi môn học: không tích hợp hệ thống SOA/ERP sẵn có của trường.

| System Name | Type | Current Role | Interaction Method |
|-------------|------|--------------|-------------------|
| — | — | **Không có hệ thống tự động hóa legacy** cho quy trình này trước dự án. Quy trình tương đương trong thực tế có thể đang thực hiện **thủ công** (giấy, Excel) hoặc qua công cụ không chuẩn hóa API. | — |

*Nếu mô tả theo đúng wording đề bài:* **None — the process is currently performed manually** (hoặc semi-manual) **outside this assignment; the delivered solution is the new automation.**

---

### 1.3 Non-Functional Requirements

Các yêu cầu phi chức năng dùng làm đầu vào cho **Utility Service** và **Microservice** candidates (mục 2.7).

| Requirement | Description |
|-------------|-------------|
| **Performance** | Phản hồi đăng nhập và các bước điều phối trong phiên thi chấp nhận được độ trễ mạng nội bộ; có cơ chế cache trạng thái tiến trình (Redis) cho UX theo dõi bước; email gửi **bất đồng bộ** qua Kafka để không chặn request chính. |
| **Security** | Mật khẩu băm (Spring Security), JWT cho phiên truy cập; **tách Auth Service** để cô lập credential và token; introspect token; giao tiếp nội bộ trong mạng Docker. |
| **Scalability** | Kiến trúc microservice + Eureka cho phép (về mặt thiết kế) nhân bản từng service; một instance MySQL/Kafka trong môi trường lab — production cần cluster. |
| **Availability** | Health check trên container; phụ thuộc `depends_on` + healthy trong Compose; chưa triển khai circuit breaker — sự cố một service có thể làm fail cả chuỗi đồng bộ Feign liên quan. |

---

## Part 2 — REST/Microservices Modeling

### 2.1 Decompose Business Process & 2.2 Filter Unsuitable Actions

Phân rã quy trình mục 1.1 thành các hành động chi tiết. Cột **Suitable?**: ✅ = có thể đóng gói/tự động hóa bởi dịch vụ; ❌ = thủ công, cần phán đoán con người, hoặc không phải trách nhiệm service.

| # | Action | Actor | Description | Suitable? |
|---|--------|-------|-------------|-----------|
| 1 | Khởi tạo phiên truy cập ứng dụng thi | Sinh viên / FE | Mở web app, tải giao diện | ✅ *(client/UI — không map 1-1 một service nghiệp vụ)* |
| 2 | Nhập username và password | Sinh viên | Nhập thông tin đăng nhập | ❌ Hành động người dùng, không đóng gói thành service |
| 3 | Xác minh danh tính (đăng nhập) | Hệ thống | Kiểm tra user/password, cấp token | ✅ |
| 4 | Thông báo lỗi nếu đăng nhập sai | Hệ thống | Trả lỗi cho UI | ✅ |
| 5 | Lấy thông tin / cấu hình bài thi | Hệ thống | Thời gian mở/đóng đề, metadata | ✅ |
| 6 | Kiểm tra thời điểm bắt đầu làm bài so với khung giờ cho phép | Hệ thống | So sánh `now` với start/end | ✅ |
| 7 | Từ chối / kết thúc nếu ngoài giờ làm bài | Hệ thống | Báo lỗi nghiệp vụ | ✅ |
| 8 | Lấy email sinh viên để thông báo | Hệ thống | Tra cứu hồ sơ sinh viên | ✅ |
| 9 | Gửi email “đã bắt đầu làm bài” | Hệ thống | Gửi qua kênh email | ✅ *(Utility + Kafka)* |
| 10 | Lấy danh sách câu hỏi (và lựa chọn) của bài thi | Hệ thống | Truy vấn ngân hàng câu hỏi | ✅ |
| 11 | Sinh viên đọc đề và chọn đáp án | Sinh viên | Tư duy, thao tác UI | ❌ Không tự động hóa được |
| 12 | Nộp bài (gửi tập đáp án) | Sinh viên | Hành động “submit” | ❌ Hành động người dùng *(payload do FE gửi)* |
| 13 | Kiểm tra thời điểm nộp so với giờ kết thúc | Hệ thống | Chống nộp trễ | ✅ |
| 14 | Từ chối bài nộp nếu quá hạn + thông báo | Hệ thống | Bảo vệ quy tắc thi | ✅ |
| 15 | Lấy đáp án đúng để chấm | Hệ thống | Truy vấn đáp án theo exam | ✅ |
| 16 | Tạo bản ghi lịch sử làm bài | Hệ thống | Khởi tạo history | ✅ |
| 17 | So khớp từng câu, tính điểm | Hệ thống | Logic chấm trong task service | ✅ |
| 18 | Lưu chi tiết câu trả lời và cập nhật điểm | Hệ thống | Ghi DB qua History Service | ✅ |
| 19 | Gửi email kết quả / thông báo sau thi | Hệ thống | Gửi bất đồng bộ | ✅ *(Utility + Kafka)* |

---

### 2.3 Entity Service Candidates

| Entity | Service Candidate | Agnostic Actions (tóm tắt) |
|--------|-------------------|------------------------------|
| **Exam** | **Exam Service** | Truy vấn thông tin bài thi; lấy cấu hình thời gian; CRUD bài thi (phạm vi quản trị) |
| **Student** | **Student Service** | Tra cứu hồ sơ, email; tạo sinh viên liên kết user |
| **Question** | **Question Service** | Lấy câu hỏi theo exam; lấy đáp án đúng để chấm; quản trị câu hỏi |
| **History** (kết quả / lần làm bài) | **History Service** | Tạo history; cập nhật từng câu trả lời và trạng thái chấm |

---

### 2.4 Task Service Candidate

| Non-agnostic Action | Task Service Candidate |
|---------------------|-------------------------|
| Điều phối end-to-end: gọi Auth → Exam → kiểm tra thời gian → Student → Kafka thông báo → Question | **Exam Join Service** |
| Điều phối nộp bài: config thời gian → đáp án đúng → tạo history → vòng lặp chấm & cập nhật history → Kafka | **Exam Join Service** |
| Theo dõi trạng thái tiến trình dài (polling status) | **Exam Join Service** (cache Redis + API status) |

---

### 2.5 Identify Resources

| Entity / Process | Resource URI (logical → implemented prefix) |
|------------------|---------------------------------------------|
| Exam | `/exams` → `/api/v1/exams` |
| Student | `/students` → `/api/v1/students` |
| Question | `/questions` → `/api/v1/questions` |
| History | `/history` → `/api/v1/history` |
| Exam joining process | `/join-exam` → `/api/v1/join-exam` |
| Authentication | `/auth` → `/api/v1/auth` |
| Notification (utility) | `/email` → `/api/v1/email` |

*(Client qua Gateway dùng path rút gọn `/exams`, `/join-exam`, …; Gateway rewrite sang `/api/v1/...` của từng service.)*

---

### 2.6 Associate Capabilities with Resources and Methods

| Service Candidate | Capability | Resource (API) | HTTP Method |
|-------------------|------------|----------------|-------------|
| **Exam Join** | Join exam (điều phối + SSE/cache status) | `/api/v1/join-exam/join/{examId}` | POST |
| **Exam Join** | Submit & score | `/api/v1/join-exam/submit/{examId}` | POST |
| **Exam Join** | Trạng thái tiến trình | `/api/v1/join-exam/status/{requestId}` | GET |
| **Auth** | Đăng nhập | `/api/v1/auth/login` | POST |
| **Auth** | Đăng ký (kèm tạo student) | `/api/v1/auth/register` | POST |
| **Auth** | Kiểm tra token | `/api/v1/auth/introspect` | POST |
| **Exam** | Danh sách / tạo bài thi | `/api/v1/exams` | GET, POST |
| **Exam** | Chi tiết bài thi | `/api/v1/exams/{id}` | GET |
| **Exam** | Cấu hình thời gian | `/api/v1/exams/{examId}/config` | GET |
| **Student** | Tạo / tra cứu sinh viên | `/api/v1/students`, `/api/v1/students/{id}`, … | POST, GET |
| **Question** | Câu hỏi theo exam / đáp án | `/api/v1/questions/exams/{examId}`, `/api/v1/questions/answers/{examId}` | GET |
| **History** | Tạo history | `/api/v1/history/{examId}` | POST |
| **History** | Cập nhật câu trả lời | `/api/v1/history/{historyId}/answer` | POST |
| **History** | Chi tiết history | `/api/v1/history/{historyId}` | GET |
| **Notification** | Gửi email | `/api/v1/email/send` | POST |

---

### 2.7 Utility Service & Microservice Candidates

| Candidate | Type (Utility / Microservice) | Justification |
|-----------|------------------------------|---------------|
| **Notification Service** | **Utility** | Gửi email là năng lực chéo (cross-cutting), tái sử dụng; tách provider (Brevo) và consume Kafka — đúng hướng utility (Erl). |
| **Auth Service** | **Microservice** | NFR **Security** + tần suất đăng nhập + cô lập credential/JWT; có thể tái sử dụng cho quy trình khác; phát triển/triển khai độc lập (Richardson — dedicated service cho identity). |

---

### 2.8 Service Composition Candidates

Sơ đồ cộng tác (logical): **Exam Join** là orchestrator; **Auth, Exam, Student, Question, History** là entity services; **Notification** nhận sự kiện Kafka.

```mermaid
sequenceDiagram
    participant FE as Frontend
    participant GW as API Gateway
    participant JN as Exam Join Service
    participant AU as Auth Service
    participant EX as Exam Service
    participant ST as Student Service
    participant QU as Question Service
    participant HI as History Service
    participant KF as Kafka
    participant NT as Notification Service

    FE->>GW: POST /join-exam/join/{examId}
    GW->>JN: forward
    JN->>AU: Feign login
    AU-->>JN: token / userId
    JN->>EX: Feign get exam + time window
    JN->>ST: Feign get student (email)
    JN->>KF: publish notification event
    KF->>NT: consume → send email
    JN->>QU: Feign get questions
    JN-->>FE: exam + questions

    FE->>GW: POST /join-exam/submit/{examId}
    GW->>JN: forward
    JN->>EX: Feign exam config
    JN->>QU: Feign correct answers
    JN->>HI: Feign create history
    loop each answer
        JN->>HI: Feign update history
    end
    JN->>KF: publish result notification
```

Hình minh họa chi tiết nhóm (nếu có trong repo):

![Service composition](asset/service_composition.png)

### 2.9 Sơ đồ các service trên mạng Docker (tổng quan)

```mermaid
flowchart TB
    FE[frontend]
    GW[gateway :8080]
    EU[eureka-server :8761]

    AUTH[auth-service :8081]
    STU[student-service :8082]
    EXA[exam-service :8083]
    QUE[question-service :8084]
    NOT[notification-service :8085]
    JN[exam-join-service :8086]
    HIS[history-service :8087]
    KF[Kafka]

    FE --> GW
    GW --> AUTH
    GW --> STU
    GW --> EXA
    GW --> QUE
    GW --> JN

    AUTH --> EU
    STU --> EU
    EXA --> EU
    QUE --> EU
    NOT --> EU
    JN --> EU
    HIS --> EU

    JN --> AUTH
    JN --> STU
    JN --> EXA
    JN --> QUE
    JN --> HIS
    AUTH --> STU
    JN --> KF
    AUTH --> KF
    KF --> NOT
```

---

## Part 3 — Service-Oriented Design

### 3.1 Uniform Contract Design — đủ 7 microservice

**OpenAPI 3:** toàn bộ spec trong `docs/api-specs/*.yaml` (không chỉ hai file mẫu `service-a.yaml` / `service-b.yaml`).

| File OpenAPI | Service |
|--------------|---------|
| `docs/api-specs/join-exam-service.yaml` | exam-join-service |
| `docs/api-specs/auth-service.yaml` | auth-service |
| `docs/api-specs/exam-service.yaml` | exam-service |
| `docs/api-specs/student-service.yaml` | student-service |
| `docs/api-specs/question-service.yaml` | question-service |
| `docs/api-specs/history-service.yaml` | history-service |
| `docs/api-specs/notification-service.yaml` | notification-service |

---

#### 1) `auth-service`

| Endpoint | Method | Media Type | Response Codes |
|----------|--------|------------|----------------|
| `/api/v1/auth/register` | POST | `application/json` | `200` |
| `/api/v1/auth/login` | POST | `application/json` | `200` |
| `/api/v1/auth/introspect` | POST | `application/json` | `200` |

---

#### 2) `student-service`

| Endpoint | Method | Media Type | Response Codes |
|----------|--------|------------|----------------|
| `/api/v1/students` | POST | `application/json` | `200` |
| `/api/v1/students/{id}` | GET | `*/*` | `200` |
| `/api/v1/students/user/{userId}` | GET | `*/*` | `200` |
| `/api/v1/students/find-email/{username}` | GET | `*/*` | `200` |

---

#### 3) `exam-service`

| Endpoint | Method | Media Type | Response Codes |
|----------|--------|------------|----------------|
| `/api/v1/exams` | GET | `*/*` | `200` |
| `/api/v1/exams` | POST | `application/json` | `200` |
| `/api/v1/exams/{id}` | GET | `*/*` | `200` |
| `/api/v1/exams/{examId}/config` | GET | `*/*` | `200` |

*Trong mã nguồn còn có `GET /api/v1/exams/{examId}/is-valid` (kiểm tra cửa sổ thời gian); có thể bổ sung vào OpenAPI nếu cần đồng bộ spec.*

---

#### 4) `question-service`

| Endpoint | Method | Media Type | Response Codes |
|----------|--------|------------|----------------|
| `/api/v1/questions` | POST | `application/json` | `200` |
| `/api/v1/questions/{id}` | GET | `*/*` | `200` |
| `/api/v1/questions/exams/{examId}` | GET | `*/*` | `200` |
| `/api/v1/questions/answers/{examId}` | GET | `*/*` | `200` |

---

#### 5) `exam-join-service`

| Endpoint | Method | Media Type | Response Codes |
|----------|--------|------------|----------------|
| `/api/v1/join-exam/join/{examId}` | POST | `application/json` | `200` |
| `/api/v1/join-exam/submit/{examId}` | POST | `application/json` | `200` |
| `/api/v1/join-exam/status/{requestId}` | GET | `*/*` | `200` |

*Header `uniqueRequestId` bắt buộc cho join/submit (theo OpenAPI và controller).*

---

#### 6) `history-service`

| Endpoint | Method | Media Type | Response Codes |
|----------|--------|------------|----------------|
| `/api/v1/history/{examId}` | POST | — | `200` |
| `/api/v1/history/{historyId}/answer` | POST | `application/json` | `200` |
| `/api/v1/history/{historyId}` | GET | `*/*` | `200` |

---

#### 7) `notification-service`

| Endpoint | Method | Media Type | Response Codes |
|----------|--------|------------|----------------|
| `/api/v1/email/send` | POST | `application/json` | `200` |

*Ngoài REST, service **consume Kafka** topic `notification-kafka-topic`.*

---

#### Gateway & Frontend

| Thành phần | Hành vi |
|------------|---------|
| **gateway** | Proxy: `/auth/**`, `/students/**`, `/exams/**`, `/questions/**`, `/join-exam/**` → rewrite sang `/api/v1/...` của từng service (URI backend qua biến môi trường). Hiện **không** route công khai trực tiếp tới **history** / **notification**. |
| **frontend** | Gọi HTTP tới gateway theo các prefix trên. |

*Chi tiết schema request/response: xem từng file YAML trong `docs/api-specs/`.*

---

### 3.2 Service Logic Design — sơ đồ luồng xử lý nội bộ (theo mẫu)

Mỗi service dùng **cùng khung**: **Nhận request** → **Validate?** → nếu **không hợp lệ** → **4xx** (trong code: `AppException` → `GlobalExceptionHandler` → thường **HTTP 400** + `BaseResponse`); nếu **hợp lệ** → **Xử lý / DB / gọi ngoài** → **200**.

> Consumer **Kafka** không trả HTTP cho client; sơ đồ nhánh Kafka được điều chỉnh tương ứng.

*Bản song song theo hướng DDD / Event Storming:* [`analysis-and-design-ddd.md`](analysis-and-design-ddd.md).

---

#### **gateway** (Spring Cloud Gateway)

**Validate:** request có khớp route đã cấu hình hay không.  
**Process:** rewrite path, proxy tới microservice.

```mermaid
flowchart TD
    A[Nhận HTTP Request] --> B{Khớp route Gateway?}
    B -->|Không hợp lệ| C[Trả 4xx / 404]
    B -->|Hợp lệ| D[(Rewrite path + Proxy tới microservice)]
    D --> E[Trả response từ backend]
```

---

#### 1) **auth-service**

**Validate:** body hợp lệ; user tồn tại; password khớp hash; token khi introspect; username chưa trùng khi đăng ký.  
**Process / DB:** JPA `UserRepository`; JWT (Nimbus); Feign → `student-service` khi register; Kafka sau đăng ký.

```mermaid
flowchart TD
    A[Nhận Request REST] --> B{Validate input + rule nghiệp vụ}
    B -->|Không hợp lệ| C[Trả 4xx - AppException]
    B -->|Hợp lệ| D[(MySQL auth_service_db + Feign Student + Kafka)]
    D --> E[Trả 200 + BaseResponse]
```

---

#### 2) **student-service**

**Validate:** dữ liệu tạo sinh viên; `id` / `userId` / `username` tồn tại khi tra cứu.  
**Process / DB:** JPA `Student`.

```mermaid
flowchart TD
    A[Nhận Request REST] --> B{Validate + tồn tại bản ghi}
    B -->|Không hợp lệ| C[Trả 4xx - AppException]
    B -->|Hợp lệ| D[(MySQL student_service_db)]
    D --> E[Trả 200 - StudentResponse / BaseResponse]
```

---

#### 3) **exam-service**

**Validate:** `ExamRequest` khi tạo; `id` / `examId` tồn tại.  
**Process / DB:** JPA Exam, ExamConfig; endpoint `is-valid` (trong code) kiểm tra thời gian.

```mermaid
flowchart TD
    A[Nhận Request REST] --> B{Validate + exam tồn tại}
    B -->|Không hợp lệ| C[Trả 4xx - AppException]
    B -->|Hợp lệ| D[(MySQL exam_service_db)]
    D --> E[Trả 200 + BaseResponse Exam / Config]
```

---

#### 4) **question-service**

**Validate:** payload tạo câu hỏi; `id` / `examId` hợp lệ.  
**Process / DB:** JPA Question/Choice; truy vấn đáp án theo exam.

```mermaid
flowchart TD
    A[Nhận Request REST] --> B{Validate + dữ liệu tồn tại}
    B -->|Không hợp lệ| C[Trả 4xx - AppException]
    B -->|Hợp lệ| D[(MySQL question_service_db)]
    D --> E[Trả 200 + BaseResponse]
```

---

#### 5) **exam-join-service** (`JoinExamService`)

**Validate:** header `uniqueRequestId` (join/submit); login qua Feign Auth; cửa sổ thời gian thi; lỗi downstream.  
**Process:** Feign → auth, exam, student, question, history; Redis (trạng thái + status); Kafka (thông báo).

```mermaid
flowchart TD
    A[Nhận Request REST] --> B{Validate header + auth + thời gian + downstream}
    B -->|Không hợp lệ| C[Trả 4xx - AppException]
    B -->|Hợp lệ| D[(Redis + Feign các service + Kafka)]
    D --> E[Trả 200 + BaseResponse]
```

---

#### 6) **history-service**

**Validate:** header `username` khi tạo history; `historyId` tồn tại; body cập nhật câu trả lời.  
**Process / DB:** JPA History / Answer.

```mermaid
flowchart TD
    A[Nhận Request REST] --> B{Validate + history tồn tại}
    B -->|Không hợp lệ| C[Trả 4xx - AppException]
    B -->|Hợp lệ| D[(MySQL history_service_db)]
    D --> E[Trả 200 + BaseResponse]
```

---

#### 7) **notification-service**

**Nhánh A — REST `POST /api/v1/email/send`**

**Validate:** `SendEmailRequest` đủ field.  
**Process:** Feign → API Brevo.

```mermaid
flowchart TD
    A[Nhận Request REST] --> B{Validate body email}
    B -->|Không hợp lệ| C[Trả 4xx - AppException]
    B -->|Hợp lệ| D[(Gửi qua Feign Brevo)]
    D --> E[Trả 200 + BaseResponse]
```

**Nhánh B — Kafka `@KafkaListener`**

**Validate:** deserialize + payload tối thiểu.  
**Process:** `EmailService.sendEmail` → Brevo (không HTTP response).

```mermaid
flowchart TD
    A[Nhận message Kafka] --> B{Payload hợp lệ?}
    B -->|Không| C[Ghi log / bỏ qua]
    B -->|Có| D[(Gửi email qua Brevo)]
    D --> E[Consumer ack - không HTTP]
```

---

### Phụ lục — Liên kết tài liệu kiến trúc triển khai

Thiết kế triển khai Docker, pattern (Gateway, Eureka, Kafka, DB per service) xem thêm: [`architecture.md`](architecture.md).
