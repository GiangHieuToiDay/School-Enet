package com.education.fschool.service;

import com.education.fschool.dto.request.TeacherRequest;
import com.education.fschool.dto.response.TeacherResponse;
import java.util.List;

public interface TeacherService {
    TeacherResponse createProfile(TeacherRequest request);
    TeacherResponse getProfile(Long id);
    TeacherResponse updateProfile(Long id, TeacherRequest request);
    void deleteProfile(Long id);
    List<TeacherResponse> getAllTeachers();
}