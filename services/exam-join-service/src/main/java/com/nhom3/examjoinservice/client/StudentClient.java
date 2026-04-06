package com.nhom3.examjoinservice.client;

import com.nhom3.examjoinservice.base.BaseResponse;
import com.nhom3.examjoinservice.dto.student_service.StudentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient("student-service")
public interface StudentClient {
    @GetMapping("api/v1/students/user/{userId}")
    StudentResponse getStudentByUserId(@PathVariable Long userId);



    @GetMapping("/api/v1/students/find-email/{username}")
    String findEmail(@PathVariable String username);
}
