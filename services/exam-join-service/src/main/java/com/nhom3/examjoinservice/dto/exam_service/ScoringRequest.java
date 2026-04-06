package com.nhom3.examjoinservice.dto.exam_service;

import com.nhom3.examjoinservice.enums.AnswerLabel;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@ToString
public class ScoringRequest {
    Map<String, AnswerLabel> answers;
    String username;
}
