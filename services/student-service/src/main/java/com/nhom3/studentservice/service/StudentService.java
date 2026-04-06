package com.nhom3.studentservice.service;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.nhom3.studentservice.dto.request.StudentCreateRequest;
import com.nhom3.studentservice.dto.response.StudentResponse;
import com.nhom3.studentservice.entity.Student;
import com.nhom3.studentservice.exception.AppException;
import com.nhom3.studentservice.repository.StudentRepository;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class StudentService {
    StudentRepository studentRepository;

    @Autowired
    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public StudentResponse createStudent(StudentCreateRequest request) {
        Student student = Student.builder()
            .userId(request.getUserId())
            .fullName(request.getFullName())
            .username(request.getUsername())
            .email(request.getEmail())
            .build();
        studentRepository.save(student);
        return StudentResponse.builder()
            .id(student.getId())
            .userId(student.getUserId())
            .fullName(student.getFullName())
            .email(student.getEmail())
            .build();
    }

    public StudentResponse getStudentById(Long id) {
        Student student = studentRepository.findById(id)
            .orElseThrow(() -> new AppException("Student not found"));
        return StudentResponse.builder()
            .id(student.getId())
            .userId(student.getUserId())
            .fullName(student.getFullName())
            .email(student.getEmail())
            .username(student.getUsername())
            .build();
    }

    public StudentResponse getStudentByUserId(Long userId) {
        Student student = studentRepository.findByUserId(userId)
            .orElseThrow(() -> new AppException("Student not found"));
        return StudentResponse.builder()
            .id(student.getId())
            .userId(student.getUserId())
            .fullName(student.getFullName())
            .email(student.getEmail())
            .username(student.getUsername())
            .build();
    }

    public String getEmailByUsername(String username) {
        Student student = studentRepository.findByUsername(username)
            .orElseThrow(() -> new AppException("Student not found"));
        return student.getEmail();
    }
}
