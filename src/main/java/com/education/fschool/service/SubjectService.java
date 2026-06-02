package com.education.fschool.service;

import com.education.fschool.dto.request.SubjectRequest;
import com.education.fschool.dto.response.SubjectResponse;
import java.util.List;

public interface SubjectService {
    SubjectResponse create(SubjectRequest request);
    SubjectResponse getById(Long id);
    List<SubjectResponse> getAll();
    void delete(Long id);
}