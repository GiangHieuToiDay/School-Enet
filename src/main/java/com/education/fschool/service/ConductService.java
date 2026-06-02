package com.education.fschool.service;

import com.education.fschool.dto.request.ConductRequest;
import com.education.fschool.dto.response.ConductResponse;

import java.util.List;

public interface ConductService {
    ConductResponse create(ConductRequest request);
    ConductResponse update(Long id, ConductRequest request);
    ConductResponse getById(Long id);
    List<ConductResponse> getByStudentId(Long studentId);
    List<ConductResponse> getByStudentAndAcademicYear(Long studentId, Long academicYearId);
    ConductResponse getByStudentAndAcademicYearAndSemester(Long studentId, Long academicYearId, Integer semester);
    void delete(Long id);
}
