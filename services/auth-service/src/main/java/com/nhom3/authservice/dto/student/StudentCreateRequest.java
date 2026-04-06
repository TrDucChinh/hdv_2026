package com.nhom3.authservice.dto.student;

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
