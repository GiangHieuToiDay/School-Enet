package com.education.fschool.controller;

import com.education.fschool.dto.request.ParentRequest;
import com.education.fschool.dto.response.ApiResponse;
import com.education.fschool.dto.response.ParentResponse;
import com.education.fschool.service.ParentService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/parents")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ParentController {

    ParentService parentService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<ParentResponse> createProfile(@RequestBody ParentRequest request) {
        return ApiResponse.<ParentResponse>builder()
                .result(parentService.createProfile(request))
                .build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<ParentResponse> getProfile(@PathVariable Long id) {
        return ApiResponse.<ParentResponse>builder()
                .result(parentService.getProfile(id))
                .build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<ParentResponse> updateProfile(@PathVariable Long id, @RequestBody ParentRequest request) {
        return ApiResponse.<ParentResponse>builder()
                .result(parentService.updateProfile(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<String> deleteProfile(@PathVariable Long id) {
        parentService.deleteProfile(id);
        return ApiResponse.<String>builder()
                .result("Parent profile deleted")
                .build();
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<ParentResponse>> getAll() {
        return ApiResponse.<List<ParentResponse>>builder()
                .result(parentService.getAllParents())
                .build();
    }
}