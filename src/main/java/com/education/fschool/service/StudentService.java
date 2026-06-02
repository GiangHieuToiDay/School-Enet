package com.education.fschool.service;

import com.education.fschool.dto.request.StudentRequest;
import com.education.fschool.dto.response.StudentResponse;
import java.util.List;

public interface StudentService {
    StudentResponse createProfile(StudentRequest request);
    StudentResponse getProfile(Long id);
    StudentResponse updateProfile(Long id, StudentRequest request);
    void deleteProfile(Long id);
    List<StudentResponse> getAllStudents();
}