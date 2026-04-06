package com.nhom3.notificationservice.exception;

import com.nhom3.notificationservice.base.BaseResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(value = AppException.class)
    ResponseEntity<BaseResponse> handlingAppException(AppException exception) {
        BaseResponse apiResponse = new BaseResponse();
        apiResponse.setCode(400);
        apiResponse.setMessage(exception.getMessage());
        return ResponseEntity.status(400).body(apiResponse);
    }
}
