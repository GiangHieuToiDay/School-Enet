package com.education.fschool.controller;

import com.education.fschool.dto.request.ParentRequest;
import com.education.fschool.dto.response.ApiResponse;
import com.education.fschool.dto.response.ParentResponse;
import com.education.fschool.service.ParentService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/parents")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ParentController {

    ParentService parentService;

    @PostMapping
    public ApiResponse<ParentResponse> createProfile(@RequestBody ParentRequest request) {
        return ApiResponse.<ParentResponse>builder()
                .result(parentService.createProfile(request))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<ParentResponse> getProfile(@PathVariable Long id) {
        return ApiResponse.<ParentResponse>builder()
                .result(parentService.getProfile(id))
                .build();
    }

    @PutMapping("/{id}")
    public ApiResponse<ParentResponse> updateProfile(@PathVariable Long id, @RequestBody ParentRequest request) {
        return ApiResponse.<ParentResponse>builder()
                .result(parentService.updateProfile(id, request))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteProfile(@PathVariable Long id) {
        parentService.deleteProfile(id);
        return ApiResponse.<String>builder()
                .result("Parent profile deleted")
                .build();
    }

    @GetMapping
    public ApiResponse<List<ParentResponse>> getAll() {
        return ApiResponse.<List<ParentResponse>>builder()
                .result(parentService.getAllParents())
                .build();
    }
}