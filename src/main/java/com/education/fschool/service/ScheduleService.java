package com.education.fschool.service;

import com.education.fschool.dto.request.ScheduleRequest;
import com.education.fschool.dto.response.ScheduleResponse;
import java.util.List;

public interface ScheduleService {
    ScheduleResponse create(ScheduleRequest request);
    List<ScheduleResponse> getAll();
    List<ScheduleResponse> getByClassId(Long classId);
    List<ScheduleResponse> getByTeacherId(Long teacherId);
    ScheduleResponse getById(Long id);
    ScheduleResponse update(Long id, ScheduleRequest request);
    void delete(Long id);
}
