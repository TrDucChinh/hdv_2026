package com.nhom3.examjoinservice.client;

import com.nhom3.examjoinservice.base.BaseResponse;
import com.nhom3.examjoinservice.dto.exam_service.AnswerResponse;
import com.nhom3.examjoinservice.dto.question_service.QuestionResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "question-service")
public interface QuestionClient {
    @GetMapping("/api/v1/questions/exams/{examId}")
    BaseResponse<List<QuestionResponse>> getQuestion(@PathVariable("examId") Long examId);

    @GetMapping("/api/v1/questions/answers/{examId}")
    BaseResponse<List<AnswerResponse>> getAnswers(@PathVariable("examId") Long examId);
}
