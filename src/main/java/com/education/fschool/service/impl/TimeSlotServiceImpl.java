package com.education.fschool.service.impl;

import com.education.fschool.dto.request.TimeSlotRequest;
import com.education.fschool.dto.response.TimeSlotResponse;
import com.education.fschool.entity.School;
import com.education.fschool.entity.TimeSlot;
import com.education.fschool.exception.AppException;
import com.education.fschool.exception.ErrorCode;
import com.education.fschool.mapper.TimeSlotMapper;
import com.education.fschool.repository.*;
import com.education.fschool.service.TimeSlotService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TimeSlotServiceImpl implements TimeSlotService {

    TimeSlotRepository repository;
    SchoolRepository schoolRepository;
    ScheduleRepository scheduleRepository;
    AttendanceRepository attendanceRepository;
    TimeSlotMapper mapper;

    @Override
    @Transactional
    public TimeSlotResponse create(TimeSlotRequest request) {
        if (!request.getSession().equals("MORNING") && !request.getSession().equals("AFTERNOON")) {
            throw new AppException(ErrorCode.INVALID_SESSION);
        }
        if (!request.getStartTime().isBefore(request.getEndTime())) {
            throw new AppException(ErrorCode.INVALID_TIME_RANGE);
        }

        School school = schoolRepository.findById(request.getSchoolId())
                .orElseThrow(() -> new AppException(ErrorCode.SCHOOL_NOT_FOUND));

        if (repository.existsBySchoolIdAndSlotNumberAndSession(request.getSchoolId(), request.getSlotNumber(), request.getSession())) {
            throw new AppException(ErrorCode.TIMESLOT_ALREADY_EXISTS);
        }

        TimeSlot entity = mapper.toEntity(request);
        entity.setSchool(school);
        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public List<TimeSlotResponse> getAll() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<TimeSlotResponse> getBySchoolId(Long schoolId) {
        return repository.findBySchoolId(schoolId).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public TimeSlotResponse getById(Long id) {
        return mapper.toResponse(repository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.TIMESLOT_NOT_FOUND)));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        TimeSlot entity = repository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.TIMESLOT_NOT_FOUND));

        if (scheduleRepository.existsByTimeSlotId(id) || attendanceRepository.existsByTimeSlotId(id)) {
            throw new AppException(ErrorCode.TIMESLOT_IN_USE);
        }

        repository.delete(entity);
    }
}
