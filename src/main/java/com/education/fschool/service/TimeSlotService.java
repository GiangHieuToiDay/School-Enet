package com.education.fschool.service;

import com.education.fschool.dto.request.TimeSlotRequest;
import com.education.fschool.dto.response.TimeSlotResponse;
import java.util.List;

public interface TimeSlotService {
    TimeSlotResponse create(TimeSlotRequest request);
    List<TimeSlotResponse> getAll();
    List<TimeSlotResponse> getBySchoolId(Long schoolId);
    TimeSlotResponse getById(Long id);
    void delete(Long id);
}
