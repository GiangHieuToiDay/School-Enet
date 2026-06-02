package com.education.fschool.service;

import com.education.fschool.dto.request.AttendanceRequest;
import com.education.fschool.dto.request.BatchAttendanceRequest;
import com.education.fschool.dto.response.AttendanceResponse;
import com.education.fschool.dto.response.AttendanceStatsResponse;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {
    AttendanceResponse create(AttendanceRequest request);
    List<AttendanceResponse> createBatch(BatchAttendanceRequest request);
    List<AttendanceResponse> getByClassAndDate(Long classId, LocalDate date);
    List<AttendanceResponse> getByStudentId(Long studentId);
    AttendanceResponse update(Long id, AttendanceRequest request);
    AttendanceStatsResponse getStudentStats(Long studentId, Long classId, LocalDate from, LocalDate to);
    List<AttendanceStatsResponse> getClassStats(Long classId, LocalDate from, LocalDate to);
}
