package com.nhom3.examjoinservice.dto.exam_service;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@ToString
public class ExamConfigResponse {
    LocalDateTime startTime;

    LocalDateTime endTime;
}
