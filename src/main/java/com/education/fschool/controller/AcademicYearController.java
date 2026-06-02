package com.education.fschool.controller;

import com.education.fschool.dto.request.AcademicYearRequest;
import com.education.fschool.dto.response.AcademicYearResponse;
import com.education.fschool.dto.response.ApiResponse;
import com.education.fschool.service.AcademicYearService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/academic-years")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AcademicYearController {
    AcademicYearService service;

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<AcademicYearResponse> create(@RequestBody AcademicYearRequest request) {
        return ApiResponse.<AcademicYearResponse>builder()
                .result(service.create(request))
                .build();
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<AcademicYearResponse>> getAll() {
        return ApiResponse.<List<AcademicYearResponse>>builder()
                .result(service.getAll())
                .build();
    }
}