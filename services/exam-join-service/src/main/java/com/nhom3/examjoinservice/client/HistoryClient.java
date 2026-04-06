package com.nhom3.examjoinservice.client;

import com.nhom3.examjoinservice.base.BaseResponse;
import com.nhom3.examjoinservice.dto.history_service.HistoryResponse;
import com.nhom3.examjoinservice.dto.history_service.SaveAnswerRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "history-service")
public interface HistoryClient {
    @PostMapping("/api/v1/history/{historyId}/answer")
    BaseResponse<HistoryResponse> updateHistory(@RequestBody SaveAnswerRequest answerRequest, @PathVariable Long historyId);

    @PostMapping("/api/v1/history/{examId}")
    BaseResponse<HistoryResponse> createHistory(@RequestHeader String username, @PathVariable Long examId);


}
