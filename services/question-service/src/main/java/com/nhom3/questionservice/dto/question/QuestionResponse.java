package com.nhom3.questionservice.dto.question;

import com.nhom3.questionservice.dto.choice.ChoiceResponse;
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
