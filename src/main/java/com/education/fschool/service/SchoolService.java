package com.education.fschool.service;

import com.education.fschool.dto.request.SchoolRequest;
import com.education.fschool.dto.response.SchoolResponse;
import java.util.List;

public interface SchoolService {
    SchoolResponse createSchool(SchoolRequest request);
    SchoolResponse getSchool(Long id);
    SchoolResponse updateSchool(Long id, SchoolRequest request);
    void deleteSchool(Long id);
    List<SchoolResponse> getAllSchools();
}