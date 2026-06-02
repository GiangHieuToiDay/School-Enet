package com.education.fschool.service;

import com.education.fschool.dto.request.ParentRequest;
import com.education.fschool.dto.response.ParentResponse;
import java.util.List;

public interface ParentService {
    ParentResponse createProfile(ParentRequest request);
    ParentResponse getProfile(Long id);
    ParentResponse updateProfile(Long id, ParentRequest request);
    void deleteProfile(Long id);
    List<ParentResponse> getAllParents();
}