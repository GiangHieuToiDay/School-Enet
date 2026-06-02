package com.education.fschool.controller;

import com.education.fschool.dto.request.ClazzRequest;
import com.education.fschool.dto.response.ApiResponse;
import com.education.fschool.dto.response.ClazzResponse;
import com.education.fschool.service.ClazzService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/classes")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ClazzController {
    ClazzService service;

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<ClazzResponse> create(@RequestBody ClazzRequest request) {
        return ApiResponse.<ClazzResponse>builder()
                .result(service.create(request))
                .build();
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<ClazzResponse>> getAll() {
        return ApiResponse.<List<ClazzResponse>>builder()
                .result(service.getAll())
                .build();
    }

    @PostMapping("/{classId}/students/{studentId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<String> addStudent(@PathVariable Long classId, @PathVariable Long studentId) {
        service.addStudentToClass(classId, studentId);
        return ApiResponse.<String>builder()
                .result("Student added to class successfully")
                .build();
    }

    @PostMapping("/{classId}/students/batch")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<String> addStudents(@PathVariable Long classId, @RequestBody java.util.List<Long> studentIds) {
        service.addStudentsToClass(classId, studentIds);
        return ApiResponse.<String>builder()
                .result("Batch students added successfully")
                .build();
    }

    @PatchMapping("/{classId}/homeroom-teacher/{teacherId}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<String> assignHomeroomTeacher(@PathVariable Long classId, @PathVariable Long teacherId) {
        service.assignHomeroomTeacher(classId, teacherId);
        return ApiResponse.<String>builder()
                .result("Homeroom teacher assigned successfully")
                .build();
    }
}