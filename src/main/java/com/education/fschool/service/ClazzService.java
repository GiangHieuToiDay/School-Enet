package com.education.fschool.service;

import com.education.fschool.dto.request.ClazzRequest;
import com.education.fschool.dto.response.ClazzResponse;
import java.util.List;

public interface ClazzService {
    ClazzResponse create(ClazzRequest request);
    ClazzResponse getById(Long id);
    List<ClazzResponse> getAll();
    void delete(Long id);
    void addStudentToClass(Long classId, Long studentId);
    void addStudentsToClass(Long classId, java.util.List<Long> studentIds);
    void assignHomeroomTeacher(Long classId, Long teacherId);
}