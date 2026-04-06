package com.nhom3.examjoinservice.dto.exam_service;

import com.nhom3.examjoinservice.enums.AnswerLabel;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@ToString
public class AnswerResponse {
    String question;
    long questionId;
    long choiceId;
    AnswerLabel correctAnswer;
}
