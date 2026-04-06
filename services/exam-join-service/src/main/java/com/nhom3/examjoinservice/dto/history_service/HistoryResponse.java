package com.nhom3.examjoinservice.dto.history_service;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@ToString
public class HistoryResponse {
    long id;

    String username;

    Long examId;

    Long score;

    private List<SaveAnswerResponse> answers;
}
