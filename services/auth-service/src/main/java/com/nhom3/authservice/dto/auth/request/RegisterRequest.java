package com.nhom3.authservice.dto.auth.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@ToString
public class RegisterRequest {
    String username;
    String password;
    String fullName;
    String email;
}
