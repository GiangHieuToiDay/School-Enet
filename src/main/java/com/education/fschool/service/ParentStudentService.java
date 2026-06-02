package com.education.fschool.service;

import com.education.fschool.dto.request.ParentStudentRequest;
import com.education.fschool.dto.response.ParentStudentResponse;
import java.util.List;

public interface ParentStudentService {
    ParentStudentResponse link(ParentStudentRequest request);
    void unlink(Long parentId, Long studentId);
    List<ParentStudentResponse> getByParentId(Long parentId);
    List<ParentStudentResponse> getByStudentId(Long studentId);
    ParentStudentResponse update(ParentStudentRequest request);
}
