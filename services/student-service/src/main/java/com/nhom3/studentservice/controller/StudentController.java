package com.nhom3.studentservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nhom3.studentservice.dto.request.StudentCreateRequest;
import com.nhom3.studentservice.dto.response.StudentResponse;
import com.nhom3.studentservice.service.StudentService;

@RestController
@RequestMapping("/api/v1/students")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
@Tag(name = "Student Controller", description = "APIs for student management")
public class StudentController {
    StudentService studentService;

    @Autowired
    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @Operation(summary = "Create a new student")
    @PostMapping
    public StudentResponse createStudent(@RequestBody StudentCreateRequest request) {
        return studentService.createStudent(request);
    }

    @Operation(summary = "Get student by ID")
    @GetMapping("/{id}")
    public StudentResponse getStudentById(@PathVariable Long id) {
        return studentService.getStudentById(id);
    }


    @Operation(summary = "Get student by user ID")
    @GetMapping("/user/{userId}")
    public StudentResponse getStudentByUserId(@PathVariable Long userId) {
        return studentService.getStudentByUserId(userId);
    }

    @Operation(summary = "Get email by username")
    @GetMapping("/find-email/{username}")
    public String getEmailByUsername(@PathVariable String username) {
        return studentService.getEmailByUsername(username);
    }

}
