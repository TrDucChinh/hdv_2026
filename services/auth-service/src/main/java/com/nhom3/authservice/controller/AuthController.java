package com.nhom3.authservice.controller;

import com.nhom3.authservice.dto.auth.request.IntrospectRequest;
import com.nhom3.authservice.dto.auth.request.LoginRequest;
import com.nhom3.authservice.dto.auth.request.RegisterRequest;
import com.nhom3.authservice.dto.auth.response.LoginResponse;
import com.nhom3.authservice.dto.auth.response.RegisterResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.nhom3.authservice.base.BaseResponse;
import com.nhom3.authservice.service.AuthService;

@RestController
@RequestMapping("/api/v1/auth")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Tag(name = "Auth Controller", description = "APIs for authentication")
public class AuthController {


     AuthService authService;

     @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Login for student")
    @PostMapping("/login")
    public BaseResponse<LoginResponse> login(@RequestBody LoginRequest request) {
        return BaseResponse.<LoginResponse>builder()
                .result(authService.login(request))
                .build();
    }

    @Operation(summary = "Register student")
    @PostMapping("/register")
    public BaseResponse<RegisterResponse> register(@RequestBody RegisterRequest request) {
        return BaseResponse.<RegisterResponse>builder()
            .result(authService.register(request))
            .build();
    }

    @Operation(summary = "Check valid token")
    @PostMapping("/introspect")
    public BaseResponse<Boolean> introspect(@RequestBody IntrospectRequest request) {
        return BaseResponse.<Boolean>builder()
            .result(authService.introspectToken(request.getToken()))
            .build();
    }
}
