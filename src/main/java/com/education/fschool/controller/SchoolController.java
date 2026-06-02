package com.education.fschool.controller;

import com.education.fschool.dto.request.SchoolRequest;
import com.education.fschool.dto.response.ApiResponse;
import com.education.fschool.dto.response.SchoolResponse;
import com.education.fschool.service.SchoolService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/schools")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SchoolController {

    SchoolService schoolService;

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<SchoolResponse> create(@RequestBody SchoolRequest request) {
        return ApiResponse.<SchoolResponse>builder()
                .result(schoolService.createSchool(request))
                .build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<SchoolResponse> get(@PathVariable Long id) {
        return ApiResponse.<SchoolResponse>builder()
                .result(schoolService.getSchool(id))
                .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<SchoolResponse> update(@PathVariable Long id, @RequestBody SchoolRequest request) {
        return ApiResponse.<SchoolResponse>builder()
                .result(schoolService.updateSchool(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<String> delete(@PathVariable Long id) {
        schoolService.deleteSchool(id);
        return ApiResponse.<String>builder()
                .result("School has been deleted")
                .build();
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<SchoolResponse>> getAll() {
        return ApiResponse.<List<SchoolResponse>>builder()
                .result(schoolService.getAllSchools())
                .build();
    }
}