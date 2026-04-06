package com.nhom3.examjoinservice.dto.history_service;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@ToString
public class SaveAnswerResponse {
    long id;
    Long questionId;
    Long choiceId;
    Boolean correct;
    String studentAnswer;
    String question;
}
