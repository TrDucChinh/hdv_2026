package com.nhom3.examservice.service;

import com.nhom3.examservice.dto.ExamRequest;
import com.nhom3.examservice.entity.Exam;
import com.nhom3.examservice.entity.ExamConfig;
import com.nhom3.examservice.exception.AppException;
import com.nhom3.examservice.repository.ExamRepository;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;


@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ExamService {
    ExamRepository examRepository;

    @Autowired
    public ExamService(ExamRepository examRepository) {
        this.examRepository = examRepository;
    }

    public Exam createExam(ExamRequest request) {
        if (request.getConfig() == null) {
            throw new AppException("Exam config not found");
        }
        Exam exam = Exam.builder()
                .name(request.getName())
                .description(request.getDescription())
                .config(
                        ExamConfig.builder()
                                .startTime(request.getConfig().getStartTime())
                                .endTime(request.getConfig().getEndTime())
                                .build()
                )
                .build();
        return examRepository.save(exam);
    }

    public Exam getExamById(Long id) {
        return examRepository.findById(id).orElseThrow(() -> new AppException("Exam not found"));
    }

    public List<Exam> getAllExams() {
        return examRepository.findAll();
    }

    public boolean isExamTimeValid(Long examId) {
        Exam exam = getExamById(examId);
        if (exam.getConfig() == null) {
            throw new AppException("Exam config not found");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = exam.getConfig().getStartTime();
        LocalDateTime endTime = exam.getConfig().getEndTime();

        return now.isAfter(startTime) && now.isBefore(endTime);
    }

    public ExamConfig getExamConfig(Long examId) {
        Exam exam = getExamById(examId);
        if (exam.getConfig() == null) {
            throw new AppException("Exam config not found");
        }
        return exam.getConfig();
    }
}
