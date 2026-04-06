package com.nhom3.studentservice.dto.request;

import lombok.Data;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@ToString
public class StudentCreateRequest {
    Long userId;
    String fullName;
    String email;
    String username;
}
