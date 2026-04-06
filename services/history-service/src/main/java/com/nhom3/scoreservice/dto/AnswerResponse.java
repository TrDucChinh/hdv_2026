package com.nhom3.scoreservice.dto;

import jakarta.persistence.Column;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@ToString
public class AnswerResponse {
    long id;
    Long questionId;
    Long choiceId;
    Boolean correct;
    String studentAnswer;
    String question;
}
