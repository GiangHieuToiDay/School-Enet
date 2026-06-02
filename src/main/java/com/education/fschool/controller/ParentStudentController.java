package com.education.fschool.controller;

import com.education.fschool.dto.request.ParentStudentRequest;
import com.education.fschool.dto.response.ApiResponse;
import com.education.fschool.dto.response.ParentStudentResponse;
import com.education.fschool.service.ParentStudentService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/parent-students")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ParentStudentController {
    ParentStudentService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<ParentStudentResponse> link(@RequestBody ParentStudentRequest request) {
        return ApiResponse.<ParentStudentResponse>builder().result(service.link(request)).build();
    }

    @DeleteMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<String> unlink(@RequestParam Long parentId, @RequestParam Long studentId) {
        service.unlink(parentId, studentId);
        return ApiResponse.<String>builder().result("Parent-student link removed successfully").build();
    }

    @GetMapping("/parent/{parentId}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<ParentStudentResponse>> getByParentId(@PathVariable Long parentId) {
        return ApiResponse.<List<ParentStudentResponse>>builder().result(service.getByParentId(parentId)).build();
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<ParentStudentResponse>> getByStudentId(@PathVariable Long studentId) {
        return ApiResponse.<List<ParentStudentResponse>>builder().result(service.getByStudentId(studentId)).build();
    }

    @PutMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<ParentStudentResponse> update(@RequestBody ParentStudentRequest request) {
        return ApiResponse.<ParentStudentResponse>builder().result(service.update(request)).build();
    }
}
