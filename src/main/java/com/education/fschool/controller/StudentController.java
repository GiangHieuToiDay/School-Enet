package com.education.fschool.controller;

import com.education.fschool.dto.request.StudentRequest;
import com.education.fschool.dto.response.ApiResponse;
import com.education.fschool.dto.response.StudentResponse;
import com.education.fschool.service.StudentService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StudentController {

    StudentService studentService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<StudentResponse> createProfile(@RequestBody StudentRequest request) {
        return ApiResponse.<StudentResponse>builder()
                .result(studentService.createProfile(request))
                .build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<StudentResponse> getProfile(@PathVariable Long id) {
        return ApiResponse.<StudentResponse>builder()
                .result(studentService.getProfile(id))
                .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<StudentResponse> updateProfile(@PathVariable Long id, @RequestBody StudentRequest request) {
        return ApiResponse.<StudentResponse>builder()
                .result(studentService.updateProfile(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<String> deleteProfile(@PathVariable Long id) {
        studentService.deleteProfile(id);
        return ApiResponse.<String>builder()
                .result("Student profile deleted")
                .build();
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<StudentResponse>> getAll() {
        return ApiResponse.<List<StudentResponse>>builder()
                .result(studentService.getAllStudents())
                .build();
    }
}