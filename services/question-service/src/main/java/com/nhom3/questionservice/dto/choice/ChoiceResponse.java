package com.nhom3.questionservice.dto.choice;

import com.nhom3.questionservice.enums.AnswerLabel;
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
