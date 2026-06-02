package com.education.fschool.controller;

import com.education.fschool.dto.request.SubjectRequest;
import com.education.fschool.dto.response.ApiResponse;
import com.education.fschool.dto.response.SubjectResponse;
import com.education.fschool.service.SubjectService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/subjects")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SubjectController {
    SubjectService service;

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<SubjectResponse> create(@RequestBody SubjectRequest request) {
        return ApiResponse.<SubjectResponse>builder()
                .result(service.create(request))
                .build();
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<SubjectResponse>> getAll() {
        return ApiResponse.<List<SubjectResponse>>builder()
                .result(service.getAll())
                .build();
    }
}