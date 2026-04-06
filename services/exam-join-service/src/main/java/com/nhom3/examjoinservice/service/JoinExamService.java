package com.nhom3.examjoinservice.service;

import com.nhom3.examjoinservice.client.*;
import com.nhom3.examjoinservice.dto.auth.LoginRequest;
import com.nhom3.examjoinservice.dto.auth.LoginResponse;
import com.nhom3.examjoinservice.dto.exam_service.AnswerResponse;
import com.nhom3.examjoinservice.dto.exam_service.ExamConfigResponse;
import com.nhom3.examjoinservice.dto.exam_service.ExamResponse;
import com.nhom3.examjoinservice.dto.exam_service.ScoringRequest;
import com.nhom3.examjoinservice.dto.question_service.QuestionResponse;
import com.nhom3.examjoinservice.dto.history_service.HistoryResponse;
import com.nhom3.examjoinservice.dto.history_service.SaveAnswerRequest;
import com.nhom3.examjoinservice.dto.student_service.StudentResponse;
import com.nhom3.examjoinservice.enums.AnswerLabel;
import com.nhom3.examjoinservice.exception.AppException;
import com.nhom3.notification.NotificationEvent;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.redisson.api.RMapCache;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class JoinExamService {
    ExamClient examClient;
    QuestionClient questionClient;
    HistoryClient historyClient;
    AuthClient authClient;
    StudentClient studentClient;

    static final Long TIME_DELAY = 1500L; // Thời gian delay 1.5 giây

    RMapCache<String, Object> cache;
    KafkaTemplate<String, NotificationEvent> kafkaTemplate;

    private static final Logger log = LogManager.getLogger(JoinExamService.class);

    @Autowired
    public JoinExamService(ExamClient examClient,
                           QuestionClient questionClient,
                           HistoryClient historyClient,
                           AuthClient authClient,
                            StudentClient studentClient,
                           RedissonClient redissonClient,
                           KafkaTemplate<String, NotificationEvent> kafkaTemplate) {
        this.examClient = examClient;
        this.questionClient = questionClient;
        this.historyClient = historyClient;
        this.authClient = authClient;
        this.studentClient = studentClient;
        this.kafkaTemplate = kafkaTemplate;
        this.cache = redissonClient.getMapCache("nhom3");
    }

    public ExamResponse joinExam(LoginRequest request, Long examId, String uniqueRequestId) throws InterruptedException {
        // Xác thực người dùng
        Long userId;
        try {
            log.info("Đang xác thực người dùng: {}", request);
            cache.put(uniqueRequestId, "Đang xác thực người dùng: " + request, 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
            LoginResponse loginResponse = authClient.login(request).getResult();
            userId = loginResponse.getId();
            boolean isAuthenticated = loginResponse.getAccessToken() != null;
            if(isAuthenticated) {
                log.info("Xác thực người dùng thành công");
                cache.put(uniqueRequestId, "Xác thực người dùng thành công", 60, TimeUnit.MINUTES);
                TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
            }
        }
        catch (Exception e) {
            log.info("Xác thực người dùng thất bại: {}", e.getMessage());
            cache.put(uniqueRequestId, "Xác thực người dùng thất bại: " + e.getMessage(), 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
            throw new AppException("Xác thực người dùng thất bại: " + e.getMessage());
        }

        // Lấy bài thi
        ExamResponse examResponse;
        try {
            log.info("Đang lấy bài thi với ID: {}", examId);
            cache.put(uniqueRequestId, "Đang lấy bài thi với ID: " + examId, 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
            examResponse = examClient.getExamById(examId).getResult();
            log.info("Lấy bài thi thành công: {}", examResponse);
            cache.put(uniqueRequestId, "Lấy bài thi thành công: " + examResponse, 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
        }
        catch (Exception e) {
            log.info("Lấy bài thi thất bại: {}", e.getMessage());
            cache.put(uniqueRequestId, "Lấy bài thi thất bại: " + e.getMessage(), 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
            throw new AppException("Lấy bài thi thất bại: " + e.getMessage());
        }

        // Kiểm tra thời gian thi
        try {
            log.info("Đang kiểm tra thời gian thi");
            cache.put(uniqueRequestId, "Đang kiểm tra thời gian thi", 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime startTime = examResponse.getConfig().getStartTime();
            LocalDateTime endTime = examResponse.getConfig().getEndTime();
            if (now.isBefore(startTime) || now.isAfter(endTime)) {
                log.error("Thời gian thi không hợp lệ");
                cache.put(uniqueRequestId, "Thời gian thi không hợp lệ", 60, TimeUnit.MINUTES);
                TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
                throw new AppException("Thời gian thi không hợp lệ");
            }
            log.info("Thời gian thi hợp lệ");
            cache.put(uniqueRequestId, "Thời gian thi hợp lệ", 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
        }
        catch (Exception e) {
            log.info("Kiểm tra thời gian thi thất bại: {}", e.getMessage());
            cache.put(uniqueRequestId, "Kiểm tra thời gian thi thất bại: " + e.getMessage(), 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
            throw new AppException("Kiểm tra thời gian thi thất bại: " + e.getMessage());
        }

        // Lấy thông tin
        String mail=null;
        try {
            log.info("Đang lấy thông tin sinh viên với userId: {}", userId);
            cache.put(uniqueRequestId, "Đang lấy thông tin sinh viên với userId: " + userId, 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
            StudentResponse studentResponse = studentClient.getStudentByUserId(userId);
            if (studentResponse == null) {
                log.info("Không tìm thấy sinh viên với userId: {}", userId);
                cache.put(uniqueRequestId, "Không tìm thấy sinh viên với userId: " + userId, 60, TimeUnit.MINUTES);
                TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
                return null;
            }
            mail = studentResponse.getEmail();
            log.info("Lấy thông tin sinh viên thành công: {}", studentResponse);
            cache.put(uniqueRequestId, "Lấy thông tin sinh viên thành công: " + studentResponse, 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
        }
        catch (Exception e) {
            log.info("Lấy thông tin sinh viên thất bại: {}", e.getMessage());
            cache.put(uniqueRequestId, "Lấy thông tin sinh viên thất bại: " + e.getMessage(), 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
        }

        // Gửi email thông báo
        try {
            log.info("Đang gửi email thông báo đến: {}", mail);
            cache.put(uniqueRequestId, "Đang gửi email thông báo đến: " + mail, 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
            NotificationEvent notificationEvent = NotificationEvent.builder()
                    .recipient(mail)
                    .subject("Welcome to HDV")
                    .message("Hello " + request.getUsername() + ", bạn đã tham gia bài thi với ID: " + examId)
                    .build();
            kafkaTemplate.send("notification-kafka-topic", notificationEvent);
            log.info("Gửi email thành công đến: {}", mail);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
        }
        catch (Exception e) {
            log.info("Gửi email thất bại: {}", e.getMessage());
            cache.put(uniqueRequestId, "Gửi email thất bại: " + e.getMessage(), 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
        }


        // Lấy danh sách câu hỏi của bài thi
        List<QuestionResponse> questionsResponse;
        try {
            log.info("Đang lấy danh sách câu hỏi của bài thi với ID: {}", examId);
            cache.put(uniqueRequestId, "Đang lấy danh sách câu hỏi của bài thi với ID: " + examId, 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
           questionsResponse = questionClient.getQuestion(examId).getResult();
           log.info("Lấy danh sách câu hỏi thành công: {}", questionsResponse);
           cache.put(uniqueRequestId, "Lấy danh sách câu hỏi thành công", 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
       }
         catch (Exception e) {
            log.info("Lấy danh sách câu hỏi thất bại: {}", e.getMessage());
            cache.put(uniqueRequestId, "Lấy danh sách câu hỏi thất bại: " + e.getMessage(), 60, TimeUnit.MINUTES);
             TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
            return null;
       }
        examResponse.setQuestions(questionsResponse);
        return examResponse;
    }

    public HistoryResponse scoreExam(Long examId, String uniqueRequestId, ScoringRequest request) throws InterruptedException {

        // Lấy cấu hình thi
        ExamConfigResponse examConfigResponse;
        try {
            log.info("Đang lấy cấu hình thi với ID: {}", examId);
            cache.put(uniqueRequestId, "Đang lấy cấu hình thi với ID: " + examId, 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
            examConfigResponse = examClient.getExamConfig(examId).getResult();
            log.info("Lấy cấu hình thi thành công: {}", examConfigResponse);
            cache.put(uniqueRequestId, "Lấy cấu hình thi thành công: " + examConfigResponse, 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
        }
        catch (Exception e) {
            log.info("Lấy cấu hình thi thất bại: {}", e.getMessage());
            cache.put(uniqueRequestId, "Lấy cấu hình thi thất bại: " + e.getMessage(), 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
            throw new AppException("Lấy cấu hình thi thất bại: " + e.getMessage());
        }

        // Kiểm tra thời gian thi
        try {
            log.info("Đang kiểm tra thời gian thi");
            cache.put(uniqueRequestId, "Đang kiểm tra thời gian thi", 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime startTime = examConfigResponse.getStartTime();
            LocalDateTime endTime = examConfigResponse.getEndTime();
            if (now.isBefore(startTime) || now.isAfter(endTime)) {
                log.error("Thời gian thi không hợp lệ");
                cache.put(uniqueRequestId, "Thời gian thi không hợp lệ", 60, TimeUnit.MINUTES);
                TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
                throw new  AppException("Thời gian thi không hợp lệ");
            }
            log.info("Thời gian thi hợp lệ");
            cache.put(uniqueRequestId, "Thời gian thi hợp lệ", 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
        }
        catch (Exception e) {
            log.info("Kiểm tra thời gian thi thất bại: {}", e.getMessage());
            cache.put(uniqueRequestId, "Kiểm tra thời gian thi thất bại: " + e.getMessage(), 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
            throw new AppException("Kiểm tra thời gian thi thất bại: " + e.getMessage());
        }

        // Lấy danh sách đáp án
        List<AnswerResponse> correctAnswers;
        try {
            log.info("Đang lấy danh sách đáp án");
            cache.put(uniqueRequestId, "Đang lấy danh sách đáp án", 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
            correctAnswers = questionClient.getAnswers(examId).getResult();
            log.info("Lấy danh sách đáp án thành công: {}", correctAnswers);
            cache.put(uniqueRequestId, "Lấy danh sách đáp án thành công: " + correctAnswers, 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
        }
        catch (Exception e) {
            log.info("Lấy danh sách đáp án thất bại: {}", e.getMessage());
            cache.put(uniqueRequestId, "Lấy danh sách đáp án thất bại: " + e.getMessage(), 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
            throw new AppException("Lấy danh sách đáp án thất bại: " + e.getMessage());
        }

        // Tạo lịch sử
        HistoryResponse historyResponse;
        try {
            log.info("Đang tạo lịch sử");
            cache.put(uniqueRequestId, "Đang tạo lịch sử", 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
            historyResponse = historyClient.createHistory(request.getUsername(), examId).getResult();
            log.info("Tạo lịch sử: {}", historyResponse);
            cache.put(uniqueRequestId, "Tạo lịch sử: " + historyResponse, 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
        }
        catch (Exception e) {
            log.info("Tạo lịch sử thất bại: {}", e.getMessage());
            cache.put(uniqueRequestId, "Tạo lịch sử thất bại: " + e.getMessage(), 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
            throw new AppException("Tạo lịch sử thất bại: " + e.getMessage());
        }

        // Tính điểm
        log.info("Đang tính điểm");
        cache.put(uniqueRequestId, "Đang tính điểm", 60, TimeUnit.MINUTES);
        TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
        int total = correctAnswers.size();
        int correct = 0;
        Map<String, AnswerLabel> studentAnswers = request.getAnswers();
        for (String key : studentAnswers.keySet()) {
            try {
                log.info("Đang lưu câu trả lời: {}", key);
                cache.put(uniqueRequestId, "Đang lưu câu trả lời: " + key, 60, TimeUnit.MINUTES);
                TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
                for (AnswerResponse answerResponse : correctAnswers) {
                    if (key.equals(String.valueOf(answerResponse.getQuestionId()))) {
                        boolean isCorrect = false;
                        if (studentAnswers.get(key).equals(answerResponse.getCorrectAnswer())) {
                            correct++;
                            isCorrect = true;
                        }
                        SaveAnswerRequest saveAnswerRequest = SaveAnswerRequest.builder()
                                .choiceId(answerResponse.getChoiceId())
                                .questionId(answerResponse.getQuestionId())
                                .correct(isCorrect)
                                .studentAnswer(studentAnswers.get(key).name())
                                .question(answerResponse.getQuestion())
                                .build();
                        historyResponse = historyClient.updateHistory(saveAnswerRequest, historyResponse.getId()).getResult();
                        log.info("Lưu câu trả lời thành công: {}", historyResponse);
                        cache.put(uniqueRequestId, "Lưu câu trả lời thành công: " + historyResponse, 60, TimeUnit.MINUTES);
                        TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
                    }
                    }
                }
            catch (Exception e) {
                log.info("Lưu câu trả lời thất bại: {}", e.getMessage());
                cache.put(uniqueRequestId, "Lưu câu trả lời thất bại: " + e.getMessage(), 60, TimeUnit.MINUTES);
                TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
            }
        }
        int score = correct;
        String status = "Số câu đúng: " + score;
        cache.put(uniqueRequestId, status, 60, TimeUnit.MINUTES);
        log.info("Số câu đúng: {}", status);
        TimeUnit.MILLISECONDS.sleep(TIME_DELAY);


        // Lấy mail
        String mail = null;
        try {
            log.info("Đang lấy email của sinh viên với username: {}", request.getUsername());
            cache.put(uniqueRequestId, "Đang lấy email của sinh viên với username: " + request.getUsername(), 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
            mail = studentClient.findEmail(request.getUsername());
            log.info("Lấy email thành công: {}", mail);
            cache.put(uniqueRequestId, "Lấy email thành công: " + mail, 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
        }
        catch (Exception e) {
            log.info("Lấy email thất bại: {}", e.getMessage());
            cache.put(uniqueRequestId, "Lấy email thất bại: " + e.getMessage(), 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
        }

        // Gửi email thông báo
        try {
            log.info("Đang gửi email thông báo đến: {}", mail);
            cache.put(uniqueRequestId, "Đang gửi email thông báo đến: " + mail, 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
            NotificationEvent notificationEvent = NotificationEvent.builder()
                    .recipient(mail)
                    .subject("Welcome to HDV")
                    .message("Hello " + request.getUsername() + ", bạn đã tham gia bài thi với ID: " + examId + " và số câu đúng của bạn là: " + score)
                    .build();
            kafkaTemplate.send("notification-kafka-topic", notificationEvent);
            log.info("Gửi email thành công đến: {}", mail);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
        }
        catch (Exception e) {
            log.info("Gửi email thất bại: {}", e.getMessage());
            cache.put(uniqueRequestId, "Gửi email thất bại: " + e.getMessage(), 60, TimeUnit.MINUTES);
            TimeUnit.MILLISECONDS.sleep(TIME_DELAY);
        }

        log.info("Số câu đúng của bạn là: {}", score);
        cache.put(uniqueRequestId, "Số câu đúng của bạn là: " + score, 60, TimeUnit.MINUTES);
        TimeUnit.MILLISECONDS.sleep(TIME_DELAY);

        return  historyResponse;
    }




    public String status(String requestId) {
        Object status = cache.get(requestId);
        if (status == null) {
            return "Request not found or expired.";
        }
        return status.toString();
    }

}
