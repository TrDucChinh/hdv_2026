package com.nhom3.studentservice.dto.response;

import lombok.Data;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@ToString
public class StudentResponse {
    Long id;
    Long userId;
    String fullName;
    String email;
    String username;
}
