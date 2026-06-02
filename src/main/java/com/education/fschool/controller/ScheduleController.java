package com.education.fschool.controller;

import com.education.fschool.dto.request.ScheduleRequest;
import com.education.fschool.dto.response.ApiResponse;
import com.education.fschool.dto.response.ScheduleResponse;
import com.education.fschool.service.ScheduleService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/schedules")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ScheduleController {
    ScheduleService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<ScheduleResponse> create(@RequestBody ScheduleRequest request) {
        return ApiResponse.<ScheduleResponse>builder().result(service.create(request)).build();
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<ScheduleResponse>> getAll() {
        return ApiResponse.<List<ScheduleResponse>>builder().result(service.getAll()).build();
    }

    @GetMapping("/class/{classId}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<ScheduleResponse>> getByClassId(@PathVariable Long classId) {
        return ApiResponse.<List<ScheduleResponse>>builder().result(service.getByClassId(classId)).build();
    }

    @GetMapping("/teacher/{teacherId}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<ScheduleResponse>> getByTeacherId(@PathVariable Long teacherId) {
        return ApiResponse.<List<ScheduleResponse>>builder().result(service.getByTeacherId(teacherId)).build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<ScheduleResponse> getById(@PathVariable Long id) {
        return ApiResponse.<ScheduleResponse>builder().result(service.getById(id)).build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<ScheduleResponse> update(@PathVariable Long id, @RequestBody ScheduleRequest request) {
        return ApiResponse.<ScheduleResponse>builder().result(service.update(id, request)).build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<String> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.<String>builder().result("Schedule deleted successfully").build();
    }
}
