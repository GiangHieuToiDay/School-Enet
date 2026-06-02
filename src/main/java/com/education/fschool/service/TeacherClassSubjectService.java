package com.education.fschool.service;

import com.education.fschool.dto.request.TeacherClassSubjectRequest;
import com.education.fschool.dto.response.TeacherClassSubjectResponse;
import java.util.List;

public interface TeacherClassSubjectService {
    TeacherClassSubjectResponse assign(TeacherClassSubjectRequest request);
    List<TeacherClassSubjectResponse> getAll();
    List<TeacherClassSubjectResponse> getByClassId(Long classId);
    List<TeacherClassSubjectResponse> getByTeacherId(Long teacherId);
    void delete(Long id);
}
