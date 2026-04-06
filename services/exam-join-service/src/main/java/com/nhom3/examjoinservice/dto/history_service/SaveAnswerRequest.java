package com.nhom3.examjoinservice.dto.history_service;

import com.nhom3.examjoinservice.enums.AnswerLabel;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@ToString
public class SaveAnswerRequest {
    String question;
    Long questionId;
    Long choiceId;
    boolean correct;
    String studentAnswer;
}
