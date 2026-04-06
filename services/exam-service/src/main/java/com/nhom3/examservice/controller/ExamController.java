package com.nhom3.examservice.controller;

import com.nhom3.examservice.dto.ExamRequest;
import com.nhom3.examservice.entity.ExamConfig;
import com.nhom3.examservice.service.ExamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.nhom3.examservice.base.BaseResponse;
import com.nhom3.examservice.entity.Exam;

import java.util.List;

@RestController
@RequestMapping("/api/v1/exams")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Tag(name = "Exam Controller", description = "APIs for exam management")
public class ExamController {

    ExamService examService;

    @Autowired
    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    @Operation(summary = "Create a new exam")
    @PostMapping
    public BaseResponse<Exam> createExam(@RequestBody ExamRequest exam) {
       return BaseResponse.<Exam>builder()
            .result(examService.createExam(exam))
            .build();
    }

    @Operation(summary = "Get exam by ID")
    @GetMapping("/{id}")
    public BaseResponse<Exam> getExamById(@PathVariable Long id) {
        return BaseResponse.<Exam>builder()
            .result(examService.getExamById(id))
            .build();
    }

    @Operation(summary = "Get All Exams")
    @GetMapping
    public BaseResponse<List<Exam>> getAllExams() {
        return BaseResponse.<List<Exam>>builder()
            .result(examService.getAllExams())
            .build();
    }

    @Operation(summary = "Check if exam time is valid")
    @GetMapping("/{examId}/is-valid")
    public BaseResponse<Boolean> isExamTimeValid(@PathVariable Long examId) {
        return BaseResponse.<Boolean>builder()
            .result(examService.isExamTimeValid(examId))
            .build();
    }

    @Operation(summary = "Get config of exam")
    @GetMapping("/{examId}/config")
    public BaseResponse<ExamConfig> getExamConfig(@PathVariable Long examId) {
        return BaseResponse.<ExamConfig>builder()
            .result(examService.getExamConfig(examId))
            .build();
    }
}
