package com.education.fschool.controller;

import com.education.fschool.dto.request.TeacherClassSubjectRequest;
import com.education.fschool.dto.response.ApiResponse;
import com.education.fschool.dto.response.TeacherClassSubjectResponse;
import com.education.fschool.service.TeacherClassSubjectService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/teacher-class-subjects")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TeacherClassSubjectController {
    TeacherClassSubjectService service;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<TeacherClassSubjectResponse> assign(@RequestBody TeacherClassSubjectRequest request) {
        return ApiResponse.<TeacherClassSubjectResponse>builder().result(service.assign(request)).build();
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<TeacherClassSubjectResponse>> getAll() {
        return ApiResponse.<List<TeacherClassSubjectResponse>>builder().result(service.getAll()).build();
    }

    @GetMapping("/class/{classId}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<TeacherClassSubjectResponse>> getByClassId(@PathVariable Long classId) {
        return ApiResponse.<List<TeacherClassSubjectResponse>>builder().result(service.getByClassId(classId)).build();
    }

    @GetMapping("/teacher/{teacherId}")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<TeacherClassSubjectResponse>> getByTeacherId(@PathVariable Long teacherId) {
        return ApiResponse.<List<TeacherClassSubjectResponse>>builder().result(service.getByTeacherId(teacherId)).build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER_TEACHER')")
    public ApiResponse<String> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.<String>builder().result("Teaching assignment deleted successfully").build();
    }
}
