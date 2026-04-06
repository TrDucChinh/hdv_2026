package com.nhom3.authservice.base;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.Access;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BaseResponse<T> {
    @Builder.Default
    private int code = 200;
    private String message;
    private T result;
}
