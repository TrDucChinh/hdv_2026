package com.nhom3.examjoinservice.dto.question_service;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@ToString
public class QuestionResponse {
    Long id;
    String questionText;
    String questionImageUrl;
    Long examId;
    List<ChoiceResponse> choices;
}
