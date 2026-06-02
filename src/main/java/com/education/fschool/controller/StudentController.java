package com.education.fschool.controller;

import com.education.fschool.dto.request.StudentRequest;
import com.education.fschool.dto.response.ApiResponse;
import com.education.fschool.dto.response.StudentResponse;
import com.education.fschool.service.StudentService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StudentController {

    StudentService studentService;

    @PostMapping
    public ApiResponse<StudentResponse> createProfile(@RequestBody StudentRequest request) {
        return ApiResponse.<StudentResponse>builder()
                .result(studentService.createProfile(request))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<StudentResponse> getProfile(@PathVariable Long id) {
        return ApiResponse.<StudentResponse>builder()
                .result(studentService.getProfile(id))
                .build();
    }

    @PutMapping("/{id}")
    public ApiResponse<StudentResponse> updateProfile(@PathVariable Long id, @RequestBody StudentRequest request) {
        return ApiResponse.<StudentResponse>builder()
                .result(studentService.updateProfile(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteProfile(@PathVariable Long id) {
        studentService.deleteProfile(id);
        return ApiResponse.<String>builder()
                .result("Student profile deleted")
                .build();
    }

    @GetMapping
    public ApiResponse<List<StudentResponse>> getAll() {
        return ApiResponse.<List<StudentResponse>>builder()
                .result(studentService.getAllStudents())
                .build();
    }
}