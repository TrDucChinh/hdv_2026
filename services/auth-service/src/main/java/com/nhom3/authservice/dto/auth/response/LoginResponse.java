package com.nhom3.authservice.dto.auth.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@ToString
public class LoginResponse {
    Long id;
    String accessToken;
    String refreshToken;
}
