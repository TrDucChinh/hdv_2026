package com.nhom3.examjoinservice.client;

import com.nhom3.examjoinservice.base.BaseResponse;
import com.nhom3.examjoinservice.dto.exam_service.ExamConfigResponse;
import com.nhom3.examjoinservice.dto.exam_service.ExamResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "exam-service")
public interface ExamClient {
    @GetMapping("/api/v1/exams/{examId}")
    BaseResponse<ExamResponse> getExamById(@PathVariable Long examId);

    @GetMapping("/api/v1/exams/{examId}/config")
    BaseResponse<ExamConfigResponse> getExamConfig(@PathVariable Long examId);
}
