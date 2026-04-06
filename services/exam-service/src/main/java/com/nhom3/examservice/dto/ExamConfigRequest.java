package com.nhom3.examservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class ExamConfigRequest {

    @JsonFormat(pattern = "HH:mm dd/MM/yyyy")
    LocalDateTime startTime;

    @JsonFormat(pattern = "HH:mm dd/MM/yyyy")
    LocalDateTime endTime;
}
