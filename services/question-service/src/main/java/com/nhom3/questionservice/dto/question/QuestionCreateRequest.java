package com.nhom3.questionservice.dto.question;

import com.nhom3.questionservice.dto.choice.ChoiceCreateRequest;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@ToString
public class QuestionCreateRequest {
    Long examId;
    String questionText;
    String questionImageUrl;
    List<ChoiceCreateRequest> choices;
}
