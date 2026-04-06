package com.nhom3.scoreservice.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@ToString
public class AnswerRequest {
    String question;
    Long questionId;
    Long choiceId;
    boolean correct;
    String studentAnswer;
}
