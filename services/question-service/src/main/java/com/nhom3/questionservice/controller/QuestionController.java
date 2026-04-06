package com.nhom3.questionservice.controller;

import com.nhom3.questionservice.base.BaseResponse;
import com.nhom3.questionservice.dto.question.AnswerResponse;
import com.nhom3.questionservice.dto.question.QuestionCreateRequest;
import com.nhom3.questionservice.dto.question.QuestionResponse;
import com.nhom3.questionservice.service.QuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/questions")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Tag(name = "Question Controller", description = "APIs for question management")
public class QuestionController {

    QuestionService questionService;

    @Autowired
    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @Operation(summary = "Create new question")
    @PostMapping
    public BaseResponse<QuestionResponse> createQuestion(@RequestBody QuestionCreateRequest request) {
        return new BaseResponse<>(200, "Success",
            questionService.createQuestion(request));
    }

    @Operation(summary = "Get question by ID")
    @GetMapping("/{id}")
    public BaseResponse<QuestionResponse> getQuestionById(@PathVariable Long id) {
        return new BaseResponse<>(200, "Success",
            questionService.getQuestionById(id));
    }

    @Operation(summary = "Get all questions by exam ID")
    @GetMapping("/exams/{examId}")
    public BaseResponse<List<QuestionResponse>> getAllQuestionsByExamId(@PathVariable Long examId) {
        return new BaseResponse<>(200, "Success",
            questionService.getAllQuestionsByExamId(examId));
    }

    @Operation(summary = "Get answer by exam ID")
    @GetMapping("/answers/{examId}")
    public BaseResponse<List<AnswerResponse>> getAnswersByExamId(@PathVariable Long examId) {
        return new BaseResponse<>(200, "Success",
            questionService.getAnswersByExamId(examId));
    }
}
