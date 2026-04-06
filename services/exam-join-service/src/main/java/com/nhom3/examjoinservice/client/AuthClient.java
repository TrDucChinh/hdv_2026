package com.nhom3.examjoinservice.client;

import com.nhom3.examjoinservice.base.BaseResponse;
import com.nhom3.examjoinservice.dto.auth.LoginRequest;
import com.nhom3.examjoinservice.dto.auth.LoginResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "auth-service")
public interface AuthClient {
    @PostMapping("/api/v1/auth/login")
    BaseResponse<LoginResponse> login(@RequestBody LoginRequest request);
}
