package com.education.fschool.controller;

import com.education.fschool.dto.request.BatchMarkRequest;
import com.education.fschool.dto.request.MarkRequest;
import com.education.fschool.dto.response.AcademicPerformanceResponse;
import com.education.fschool.dto.response.ApiResponse;
import com.education.fschool.dto.response.GpaResponse;
import com.education.fschool.dto.response.MarkResponse;
import com.education.fschool.service.MarkService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/marks")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MarkController {
    MarkService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<MarkResponse> create(@RequestBody MarkRequest request) {
        return ApiResponse.<MarkResponse>builder().result(service.create(request)).build();
    }

    @PostMapping("/batch")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<List<MarkResponse>> createBatch(@RequestBody BatchMarkRequest request) {
        return ApiResponse.<List<MarkResponse>>builder().result(service.createBatch(request)).build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<MarkResponse> getById(@PathVariable Long id) {
        return ApiResponse.<MarkResponse>builder().result(service.getById(id)).build();
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<MarkResponse>> getByStudentId(@PathVariable Long studentId) {
        return ApiResponse.<List<MarkResponse>>builder().result(service.getByStudentId(studentId)).build();
    }

    @GetMapping("/student/{studentId}/subject/{subjectId}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<MarkResponse>> getByStudentAndSubject(@PathVariable Long studentId, @PathVariable Long subjectId) {
        return ApiResponse.<List<MarkResponse>>builder().result(service.getByStudentAndSubject(studentId, subjectId)).build();
    }

    @GetMapping("/class/{classId}/subject/{subjectId}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<MarkResponse>> getByClassAndSubjectAndSemester(
            @PathVariable Long classId, @PathVariable Long subjectId, @RequestParam Integer semester) {
        return ApiResponse.<List<MarkResponse>>builder()
                .result(service.getByClassAndSubjectAndSemester(classId, subjectId, semester)).build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<MarkResponse> update(@PathVariable Long id, @RequestBody MarkRequest request) {
        return ApiResponse.<MarkResponse>builder().result(service.update(id, request)).build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<String> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.<String>builder().result("Mark deleted successfully").build();
    }

    @GetMapping("/gpa/student/{studentId}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<GpaResponse> calculateGpa(
            @PathVariable Long studentId, @RequestParam Long academicYearId, @RequestParam Integer semester) {
        return ApiResponse.<GpaResponse>builder().result(service.calculateGpa(studentId, academicYearId, semester)).build();
    }

    @GetMapping("/gpa/student/{studentId}/year")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<GpaResponse> calculateYearGpa(
            @PathVariable Long studentId, @RequestParam Long academicYearId) {
        return ApiResponse.<GpaResponse>builder().result(service.calculateYearGpa(studentId, academicYearId)).build();
    }

    @GetMapping("/performance/student/{studentId}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<AcademicPerformanceResponse> classifySemesterPerformance(
            @PathVariable Long studentId, @RequestParam Long academicYearId, @RequestParam Integer semester) {
        return ApiResponse.<AcademicPerformanceResponse>builder()
                .result(service.classifySemesterPerformance(studentId, academicYearId, semester)).build();
    }

    @GetMapping("/performance/student/{studentId}/year")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<AcademicPerformanceResponse> classifyYearPerformance(
            @PathVariable Long studentId, @RequestParam Long academicYearId) {
        return ApiResponse.<AcademicPerformanceResponse>builder()
                .result(service.classifyYearPerformance(studentId, academicYearId)).build();
    }
}
