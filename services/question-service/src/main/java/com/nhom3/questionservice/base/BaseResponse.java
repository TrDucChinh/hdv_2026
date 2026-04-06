package com.nhom3.questionservice.base;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BaseResponse<T> {
    private int code = 200;
    private String message;
    private T result;

    public BaseResponse(int code, String message, T result) {
        this.code = code;
        this.message = message;
        this.result = result;
    }
}
