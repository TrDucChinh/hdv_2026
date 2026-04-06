package com.nhom3.scoreservice.controller;

import com.nhom3.scoreservice.base.BaseResponse;
import com.nhom3.scoreservice.dto.AnswerRequest;
import com.nhom3.scoreservice.dto.HistoryResponse;
import com.nhom3.scoreservice.service.HistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/history")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Tag(name = "History Controller", description = "APIs for managing exam history")
public class HistoryController {

    HistoryService historyService;

    @Autowired
    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    @PostMapping("/{examId}")
    @Operation(summary = "Create a new exam history")
    BaseResponse<HistoryResponse> createHistory(@RequestHeader String username, @PathVariable Long examId) {
        return BaseResponse.<HistoryResponse>builder()
                .result(historyService.createHistory(username, examId))
                .build();
    }

    @PostMapping("/{historyId}/answer")
    @Operation(summary = "Update exam history with answers")
    BaseResponse<HistoryResponse> updateHistory(@RequestBody AnswerRequest answerRequest, @PathVariable Long historyId) {
        return BaseResponse.<HistoryResponse>builder()
                .result(historyService.updateHistory(historyId, answerRequest))
                .build();
    }

    @GetMapping("/{historyId}")
    @Operation(summary = "Get exam history by ID")
    BaseResponse<HistoryResponse> getHistory(@PathVariable Long historyId) {
        return BaseResponse.<HistoryResponse>builder()
                .result(historyService.getHistory(historyId))
                .build();
    }

}
