package com.nhom3.authservice.client;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.nhom3.authservice.dto.student.StudentCreateRequest;
import com.nhom3.authservice.dto.student.StudentResponse;

@FeignClient(name = "student-service")
public interface StudentClient {
    @PostMapping(value = "/api/v1/students", produces = MediaType.APPLICATION_JSON_VALUE)
    StudentResponse createStudent(@RequestBody StudentCreateRequest studentRequest);

    @GetMapping("/api/v1/students/user/{userId}")
    StudentResponse getStudentByUserId(@PathVariable Long userId);
}
