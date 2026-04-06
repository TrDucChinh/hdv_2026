package com.nhom3.examjoinservice.controller;

import com.nhom3.examjoinservice.base.BaseResponse;
import com.nhom3.examjoinservice.dto.auth.LoginRequest;
import com.nhom3.examjoinservice.dto.exam_service.ExamResponse;
import com.nhom3.examjoinservice.dto.exam_service.ScoringRequest;
import com.nhom3.examjoinservice.dto.history_service.HistoryResponse;
import com.nhom3.examjoinservice.dto.question_service.QuestionResponse;
import com.nhom3.examjoinservice.service.JoinExamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/join-exam")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Join Exam Controller", description = "APIs for joining and submitting exams")
public class JoinExamController {

    JoinExamService joinExamService;

    @Autowired
    public JoinExamController(JoinExamService joinExamService) {
        this.joinExamService = joinExamService;
    }

    @PostMapping("/join/{examId}")
    @Operation(summary = "Join an exam")
    BaseResponse<ExamResponse> joinExam(@PathVariable Long examId, @RequestBody LoginRequest request, @RequestHeader String uniqueRequestId) throws InterruptedException {
        return BaseResponse.<ExamResponse>builder()
                .result(joinExamService.joinExam(request, examId, uniqueRequestId))
                .build();
    }

    @Operation(summary = "Submit answer")
    @PostMapping("/submit/{examId}")
    BaseResponse<HistoryResponse> submitExam(@PathVariable Long examId, @RequestHeader String uniqueRequestId, @RequestBody ScoringRequest scoringRequest) throws InterruptedException {
        return BaseResponse.<HistoryResponse>builder()
                .result(joinExamService.scoreExam(examId, uniqueRequestId, scoringRequest))
                .build();
    }

    @Operation(summary = "Get status of the process")
    @GetMapping("/status/{requestId}")
    BaseResponse<String> status(@PathVariable String requestId) {
        return BaseResponse.<String>builder()
                .result(joinExamService.status(requestId))
                .build();
    }

}
