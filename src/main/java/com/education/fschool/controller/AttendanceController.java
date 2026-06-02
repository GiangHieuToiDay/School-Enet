package com.education.fschool.controller;

import com.education.fschool.dto.request.AttendanceRequest;
import com.education.fschool.dto.request.BatchAttendanceRequest;
import com.education.fschool.dto.response.ApiResponse;
import com.education.fschool.dto.response.AttendanceResponse;
import com.education.fschool.dto.response.AttendanceStatsResponse;
import com.education.fschool.service.AttendanceService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/attendance")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AttendanceController {
    AttendanceService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<AttendanceResponse> create(@RequestBody AttendanceRequest request) {
        return ApiResponse.<AttendanceResponse>builder().result(service.create(request)).build();
    }

    @PostMapping("/batch")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<List<AttendanceResponse>> createBatch(@RequestBody BatchAttendanceRequest request) {
        return ApiResponse.<List<AttendanceResponse>>builder().result(service.createBatch(request)).build();
    }

    @GetMapping("/class/{classId}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<AttendanceResponse>> getByClassAndDate(
            @PathVariable Long classId, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ApiResponse.<List<AttendanceResponse>>builder().result(service.getByClassAndDate(classId, date)).build();
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<AttendanceResponse>> getByStudentId(@PathVariable Long studentId) {
        return ApiResponse.<List<AttendanceResponse>>builder().result(service.getByStudentId(studentId)).build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<AttendanceResponse> update(@PathVariable Long id, @RequestBody AttendanceRequest request) {
        return ApiResponse.<AttendanceResponse>builder().result(service.update(id, request)).build();
    }

    @GetMapping("/stats/student/{studentId}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<AttendanceStatsResponse> getStudentStats(
            @PathVariable Long studentId, @RequestParam Long classId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ApiResponse.<AttendanceStatsResponse>builder()
                .result(service.getStudentStats(studentId, classId, from, to)).build();
    }

    @GetMapping("/stats/class/{classId}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<AttendanceStatsResponse>> getClassStats(
            @PathVariable Long classId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ApiResponse.<List<AttendanceStatsResponse>>builder()
                .result(service.getClassStats(classId, from, to)).build();
    }
}
