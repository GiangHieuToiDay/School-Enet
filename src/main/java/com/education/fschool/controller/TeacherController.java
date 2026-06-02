package com.education.fschool.controller;

import com.education.fschool.dto.request.TeacherRequest;
import com.education.fschool.dto.response.ApiResponse;
import com.education.fschool.dto.response.TeacherResponse;
import com.education.fschool.service.TeacherService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/teachers")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TeacherController {

    TeacherService teacherService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<TeacherResponse> createProfile(@RequestBody TeacherRequest request) {
        return ApiResponse.<TeacherResponse>builder()
                .result(teacherService.createProfile(request))
                .build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<TeacherResponse> getProfile(@PathVariable Long id) {
        return ApiResponse.<TeacherResponse>builder()
                .result(teacherService.getProfile(id))
                .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<TeacherResponse> updateProfile(@PathVariable Long id, @RequestBody TeacherRequest request) {
        return ApiResponse.<TeacherResponse>builder()
                .result(teacherService.updateProfile(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<String> deleteProfile(@PathVariable Long id) {
        teacherService.deleteProfile(id);
        return ApiResponse.<String>builder()
                .result("Teacher profile deleted")
                .build();
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<TeacherResponse>> getAll() {
        return ApiResponse.<List<TeacherResponse>>builder()
                .result(teacherService.getAllTeachers())
                .build();
    }
}