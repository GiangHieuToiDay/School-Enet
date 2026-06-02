package com.education.fschool.controller;

import com.education.fschool.dto.request.ConductRequest;
import com.education.fschool.dto.response.ApiResponse;
import com.education.fschool.dto.response.ConductResponse;
import com.education.fschool.service.ConductService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/conducts")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConductController {
    ConductService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<ConductResponse> create(@RequestBody ConductRequest request) {
        return ApiResponse.<ConductResponse>builder().result(service.create(request)).build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<ConductResponse> getById(@PathVariable Long id) {
        return ApiResponse.<ConductResponse>builder().result(service.getById(id)).build();
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<ConductResponse>> getByStudentId(@PathVariable Long studentId) {
        return ApiResponse.<List<ConductResponse>>builder().result(service.getByStudentId(studentId)).build();
    }

    @GetMapping("/student/{studentId}/year/{academicYearId}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<ConductResponse>> getByStudentAndAcademicYear(
            @PathVariable Long studentId, @PathVariable Long academicYearId) {
        return ApiResponse.<List<ConductResponse>>builder()
                .result(service.getByStudentAndAcademicYear(studentId, academicYearId)).build();
    }

    @GetMapping("/student/{studentId}/year/{academicYearId}/semester/{semester}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<ConductResponse> getByStudentAndAcademicYearAndSemester(
            @PathVariable Long studentId, @PathVariable Long academicYearId, @PathVariable Integer semester) {
        return ApiResponse.<ConductResponse>builder()
                .result(service.getByStudentAndAcademicYearAndSemester(studentId, academicYearId, semester)).build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<ConductResponse> update(@PathVariable Long id, @RequestBody ConductRequest request) {
        return ApiResponse.<ConductResponse>builder().result(service.update(id, request)).build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<String> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.<String>builder().result("Conduct deleted successfully").build();
    }
}
