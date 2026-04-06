package com.nhom3.examjoinservice.dto.question_service;

import com.nhom3.examjoinservice.enums.AnswerLabel;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@ToString
public class ChoiceResponse {
    Long id;
    AnswerLabel choiceLabel;
    String answerText;
    String answerImageUrl;
}
