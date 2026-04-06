
-- Insert into auth_service_db.user
INSERT INTO auth_service_db.user (username, password)
VALUES ('nhom3', '$2a$10$qIih63DON7LReULLHLhYguso9O.X5bXMjQsSAgEsxlcNe7n6OI9PC'),
       ('chinhtd', '$2a$10$IoTePbS7vPNYPyJi17fXDu.bvWAbLQm3Vqsg6/9U575qJP61WxEN.'),
       ('ducchinh', '$2a$10$ADGCuwQT2qaOIsHCPFhGXO4pihy3NbEzHQBBYhGl6X/ZOxhD4OeS.');

-- Insert into student_service_db.student
INSERT INTO student_service_db.student (user_id, username, full_name, email)
VALUES (1, 'nhom3', 'John Doe', 'chinh12apt@gmail.com'),
       (2, 'chinhtd', 'Jane Smith', 'chinh12apt@gmail.com'),
       (3, 'ducchinh', 'Bob Jones', 'chinh12apt@gmail.com');

-- Insert into exam_service_db.exam_config
INSERT INTO exam_service_db.exam_config (start_time, end_time)
VALUES ('2020-06-01 10:00:00.000000', '2030-06-01 10:00:00.000000'),
       ('2020-06-02 10:00:00.000000', '2030-06-02 10:00:00.000000');

-- Insert into exam_service_db.exam
INSERT INTO exam_service_db.exam (name, description, config_id)
VALUES ('Math Midterm', 'Midterm exam for Algebra', 1),
       ('Science Final', 'Final exam for Physics', 2),
       ('Math', 'Midterm exam for Algebra', 1);

-- Insert into question_service_db.question
INSERT INTO question_service_db.question (exam_id, question_text, question_image_url)
VALUES (1, 'What is 2 + 2?', NULL),
       (1, 'Solve for x: 2x + 3 = 7', NULL),
       (2, 'What is the speed of light?', NULL),
       (3, '1 + 3 = ', NULL),
       (3, 'x + 2 = 4, find x? ', NULL),
       (3, 'What is the largest ocean on Earth?', NULL);

-- Insert into question_service_db.choice
INSERT INTO question_service_db.choice (question_id, choice_label, answer_text, answer_image_url, is_correct, choice_order)
VALUES (4, 'A', '3', NULL, FALSE, 0),
       (4, 'B', '4', NULL, TRUE, 1),
       (4, 'C', '5', NULL, FALSE, 2),
       (4, 'D', '6', NULL, FALSE, 3),
       (5, 'A', 'x = 1', NULL, FALSE, 0),
       (5, 'B', 'x = 2', NULL, TRUE, 1),
       (5, 'C', 'x = 3', NULL, FALSE, 2),
       (5, 'D', 'x = 3', NULL, FALSE, 3),
       (6, 'A', '300,000 km/s', NULL, TRUE, 0),
       (6, 'B', '150,000 km/s', NULL, FALSE, 1),
       (6, 'C', '450,000 km/s', NULL, FALSE, 2),
       (6, 'D', '450,000 km/s', NULL, FALSE, 3);

