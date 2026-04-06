-- Create databases for each service
CREATE
DATABASE IF NOT EXISTS auth_service_db;
CREATE
DATABASE IF NOT EXISTS join_exam_service_db;
CREATE
DATABASE IF NOT EXISTS exam_service_db;
CREATE
DATABASE IF NOT EXISTS notification_service_db;
CREATE
DATABASE IF NOT EXISTS question_service_db;
CREATE
DATABASE IF NOT EXISTS history_service_db;
CREATE
DATABASE IF NOT EXISTS student_service_db;

-- Grant privileges to root user for all databases
GRANT ALL PRIVILEGES ON auth_service_db.* TO
'root'@'%';
GRANT ALL PRIVILEGES ON join_exam_service_db.* TO
'root'@'%';
GRANT ALL PRIVILEGES ON exam_service_db.* TO
'root'@'%';
GRANT ALL PRIVILEGES ON notification_service_db.* TO
'root'@'%';
GRANT ALL PRIVILEGES ON question_service_db.* TO
'root'@'%';
GRANT ALL PRIVILEGES ON history_service_db.* TO
'root'@'%';
GRANT ALL PRIVILEGES ON student_service_db.* TO
'root'@'%';

FLUSH
PRIVILEGES;

-- Create table for auth_service_db.user
CREATE TABLE auth_service_db.user
(
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255)        NOT NULL
);

-- Create table for student_service_db.student
CREATE TABLE student_service_db.student
(
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id   BIGINT       NOT NULL,
    username  VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    email     VARCHAR(255) NOT NULL
);

-- Create table for exam_service_db.exam_config
CREATE TABLE exam_service_db.exam_config
(
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    start_time DATETIME NOT NULL,
    end_time   DATETIME NOT NULL
);

-- Create table for exam_service_db.exam
CREATE TABLE exam_service_db.exam
(
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    description TEXT,
    config_id   BIGINT       NOT NULL,
    FOREIGN KEY (config_id) REFERENCES exam_service_db.exam_config (id)
);

-- Create table for question_service_db.question
CREATE TABLE question_service_db.question
(
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_id            BIGINT NOT NULL,
    question_text      TEXT   NOT NULL,
    question_image_url TEXT
);

-- Create table for question_service_db.choice
CREATE TABLE question_service_db.choice
(
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_id      BIGINT  NOT NULL,
    choice_label     ENUM('A', 'B', 'C', 'D') NOT NULL,
    answer_text      TEXT,
    answer_image_url TEXT,
    is_correct       BOOLEAN NOT NULL,
    choice_order     INT     NOT NULL,
    FOREIGN KEY (question_id) REFERENCES question_service_db.question (id)
);
