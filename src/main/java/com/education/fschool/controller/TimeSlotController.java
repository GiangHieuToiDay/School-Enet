package com.education.fschool.controller;

import com.education.fschool.dto.request.TimeSlotRequest;
import com.education.fschool.dto.response.ApiResponse;
import com.education.fschool.dto.response.TimeSlotResponse;
import com.education.fschool.service.TimeSlotService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/time-slots")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TimeSlotController {
    TimeSlotService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<TimeSlotResponse> create(@RequestBody TimeSlotRequest request) {
        return ApiResponse.<TimeSlotResponse>builder().result(service.create(request)).build();
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<TimeSlotResponse>> getAll() {
        return ApiResponse.<List<TimeSlotResponse>>builder().result(service.getAll()).build();
    }

    @GetMapping("/school/{schoolId}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<TimeSlotResponse>> getBySchoolId(@PathVariable Long schoolId) {
        return ApiResponse.<List<TimeSlotResponse>>builder().result(service.getBySchoolId(schoolId)).build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<TimeSlotResponse> getById(@PathVariable Long id) {
        return ApiResponse.<TimeSlotResponse>builder().result(service.getById(id)).build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<String> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.<String>builder().result("Time slot deleted successfully").build();
    }
}
