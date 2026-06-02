package com.education.fschool.service;

import com.education.fschool.dto.request.BatchMarkRequest;
import com.education.fschool.dto.request.MarkRequest;
import com.education.fschool.dto.response.AcademicPerformanceResponse;
import com.education.fschool.dto.response.GpaResponse;
import com.education.fschool.dto.response.MarkResponse;
import java.util.List;

public interface MarkService {
    MarkResponse create(MarkRequest request);
    List<MarkResponse> createBatch(BatchMarkRequest request);
    MarkResponse getById(Long id);
    List<MarkResponse> getByStudentId(Long studentId);
    List<MarkResponse> getByStudentAndSubject(Long studentId, Long subjectId);
    List<MarkResponse> getByClassAndSubjectAndSemester(Long classId, Long subjectId, Integer semester);
    MarkResponse update(Long id, MarkRequest request);
    void delete(Long id);
    GpaResponse calculateGpa(Long studentId, Long academicYearId, Integer semester);
    GpaResponse calculateYearGpa(Long studentId, Long academicYearId);
    AcademicPerformanceResponse classifySemesterPerformance(Long studentId, Long academicYearId, Integer semester);
    AcademicPerformanceResponse classifyYearPerformance(Long studentId, Long academicYearId);
}
