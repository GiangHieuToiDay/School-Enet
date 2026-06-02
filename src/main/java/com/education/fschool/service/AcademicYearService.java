package com.education.fschool.service;

import com.education.fschool.dto.request.AcademicYearRequest;
import com.education.fschool.dto.response.AcademicYearResponse;
import java.util.List;

public interface AcademicYearService {
    AcademicYearResponse create(AcademicYearRequest request);
    AcademicYearResponse getById(Long id);
    List<AcademicYearResponse> getAll();
    void delete(Long id);
}