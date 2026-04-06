package com.nhom3.examjoinservice.dto.exam_service;


import com.nhom3.examjoinservice.dto.question_service.QuestionResponse;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@ToString
public class ExamResponse {

    Long id;

    String name;

    String description;

    ExamConfigResponse config;

    List<QuestionResponse> questions;

}
