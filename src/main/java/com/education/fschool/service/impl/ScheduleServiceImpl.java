package com.education.fschool.service.impl;

import com.education.fschool.dto.request.ScheduleRequest;
import com.education.fschool.dto.response.ScheduleResponse;
import com.education.fschool.entity.*;
import com.education.fschool.exception.AppException;
import com.education.fschool.exception.ErrorCode;
import com.education.fschool.mapper.ScheduleMapper;
import com.education.fschool.repository.*;
import com.education.fschool.service.ScheduleService;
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
public class ScheduleServiceImpl implements ScheduleService {

    ScheduleRepository repository;
    ClazzRepository clazzRepository;
    SubjectRepository subjectRepository;
    TeacherRepository teacherRepository;
    TimeSlotRepository timeSlotRepository;
    TeacherClassSubjectRepository teacherClassSubjectRepository;
    ScheduleMapper mapper;

    @Override
    @Transactional
    public ScheduleResponse create(ScheduleRequest request) {
        Clazz clazz = clazzRepository.findById(request.getClassId())
                .orElseThrow(() -> new AppException(ErrorCode.CLASS_NOT_FOUND));
        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new AppException(ErrorCode.SUBJECT_NOT_FOUND));
        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new AppException(ErrorCode.TEACHER_NOT_FOUND));
        TimeSlot timeSlot = timeSlotRepository.findById(request.getTimeSlotId())
                .orElseThrow(() -> new AppException(ErrorCode.TIMESLOT_NOT_FOUND));
        validateScheduleRequest(request, null);
        return mapper.toResponse(repository.save(buildEntity(request, clazz, subject, teacher, timeSlot)));
    }

    @Override
    public List<ScheduleResponse> getAll() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ScheduleResponse> getByClassId(Long classId) {
        return repository.findByClazzId(classId).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ScheduleResponse> getByTeacherId(Long teacherId) {
        return repository.findByTeacherId(teacherId).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ScheduleResponse getById(Long id) {
        return mapper.toResponse(repository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.SCHEDULE_NOT_FOUND)));
    }

    @Override
    @Transactional
    public ScheduleResponse update(Long id, ScheduleRequest request) {
        repository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.SCHEDULE_NOT_FOUND));
        Clazz clazz = clazzRepository.findById(request.getClassId())
                .orElseThrow(() -> new AppException(ErrorCode.CLASS_NOT_FOUND));
        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new AppException(ErrorCode.SUBJECT_NOT_FOUND));
        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new AppException(ErrorCode.TEACHER_NOT_FOUND));
        TimeSlot timeSlot = timeSlotRepository.findById(request.getTimeSlotId())
                .orElseThrow(() -> new AppException(ErrorCode.TIMESLOT_NOT_FOUND));
        validateScheduleRequest(request, id);
        Schedule entity = buildEntity(request, clazz, subject, teacher, timeSlot);
        entity.setId(id);
        return mapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Schedule entity = repository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.SCHEDULE_NOT_FOUND));
        repository.delete(entity);
    }

    private void validateScheduleRequest(ScheduleRequest request, Long excludeId) {
        Clazz clazz = clazzRepository.findById(request.getClassId())
                .orElseThrow(() -> new AppException(ErrorCode.CLASS_NOT_FOUND));
        subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new AppException(ErrorCode.SUBJECT_NOT_FOUND));
        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new AppException(ErrorCode.TEACHER_NOT_FOUND));
        timeSlotRepository.findById(request.getTimeSlotId())
                .orElseThrow(() -> new AppException(ErrorCode.TIMESLOT_NOT_FOUND));

        if (request.getDayOfWeek() < 2 || request.getDayOfWeek() > 8) {
            throw new AppException(ErrorCode.INVALID_DAY_OF_WEEK);
        }
        if (!"ACTIVE".equals(clazz.getStatus())) {
            throw new AppException(ErrorCode.CLASS_NOT_ACTIVE);
        }
        if (!teacherClassSubjectRepository.existsByTeacherIdAndClazzIdAndSubjectId(
                request.getTeacherId(), request.getClassId(), request.getSubjectId())) {
            throw new AppException(ErrorCode.TEACHER_NOT_ASSIGNED_TO_SUBJECT);
        }

        if (excludeId == null) {
            if (repository.existsByTeacherIdAndDayOfWeekAndTimeSlotId(
                    request.getTeacherId(), request.getDayOfWeek(), request.getTimeSlotId())) {
                throw new AppException(ErrorCode.SCHEDULE_TEACHER_CONFLICT);
            }
            if (repository.existsByClazzIdAndDayOfWeekAndTimeSlotId(
                    request.getClassId(), request.getDayOfWeek(), request.getTimeSlotId())) {
                throw new AppException(ErrorCode.SCHEDULE_CLASS_CONFLICT);
            }
            if (request.getRoomName() != null && !request.getRoomName().isBlank()
                    && repository.existsByRoomNameAndDayOfWeekAndTimeSlotId(
                    request.getRoomName(), request.getDayOfWeek(), request.getTimeSlotId())) {
                throw new AppException(ErrorCode.SCHEDULE_ROOM_CONFLICT);
            }
        } else {
            if (repository.existsByTeacherIdAndDayOfWeekAndTimeSlotIdAndIdNot(
                    request.getTeacherId(), request.getDayOfWeek(), request.getTimeSlotId(), excludeId)) {
                throw new AppException(ErrorCode.SCHEDULE_TEACHER_CONFLICT);
            }
            if (repository.existsByClazzIdAndDayOfWeekAndTimeSlotIdAndIdNot(
                    request.getClassId(), request.getDayOfWeek(), request.getTimeSlotId(), excludeId)) {
                throw new AppException(ErrorCode.SCHEDULE_CLASS_CONFLICT);
            }
            if (request.getRoomName() != null && !request.getRoomName().isBlank()
                    && repository.existsByRoomNameAndDayOfWeekAndTimeSlotIdAndIdNot(
                    request.getRoomName(), request.getDayOfWeek(), request.getTimeSlotId(), excludeId)) {
                throw new AppException(ErrorCode.SCHEDULE_ROOM_CONFLICT);
            }
        }
    }

    private Schedule buildEntity(ScheduleRequest request, Clazz clazz, Subject subject,
                                  Teacher teacher, TimeSlot timeSlot) {
        return Schedule.builder()
                .clazz(clazz)
                .subject(subject)
                .teacher(teacher)
                .timeSlot(timeSlot)
                .dayOfWeek(request.getDayOfWeek())
                .roomName(request.getRoomName())
                .build();
    }
}
