package com.education.fschool.service.impl;

import com.education.fschool.dto.request.AttendanceRequest;
import com.education.fschool.dto.request.BatchAttendanceRequest;
import com.education.fschool.dto.response.AttendanceResponse;
import com.education.fschool.dto.response.AttendanceStatsResponse;
import com.education.fschool.entity.*;
import com.education.fschool.exception.AppException;
import com.education.fschool.exception.ErrorCode;
import com.education.fschool.mapper.AttendanceMapper;
import com.education.fschool.repository.*;
import com.education.fschool.service.AttendanceService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AttendanceServiceImpl implements AttendanceService {

    AttendanceRepository repository;
    StudentRepository studentRepository;
    ClazzRepository clazzRepository;
    TeacherRepository teacherRepository;
    TimeSlotRepository timeSlotRepository;
    ClassSubscriptionRepository classSubscriptionRepository;
    AttendanceMapper mapper;

    @Override
    @Transactional
    public AttendanceResponse create(AttendanceRequest request) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new AppException(ErrorCode.STUDENT_NOT_FOUND));
        Clazz clazz = clazzRepository.findById(request.getClassId())
                .orElseThrow(() -> new AppException(ErrorCode.CLASS_NOT_FOUND));
        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new AppException(ErrorCode.TEACHER_NOT_FOUND));
        TimeSlot timeSlot = timeSlotRepository.findById(request.getTimeSlotId())
                .orElseThrow(() -> new AppException(ErrorCode.TIMESLOT_NOT_FOUND));
        validateAttendanceRequest(request, student.getId(), null);
        Optional<Attendance> existing = repository.findByStudentIdAndClazzIdAndDateAndTimeSlotId(
                request.getStudentId(), request.getClassId(), request.getDate(), request.getTimeSlotId());
        if (existing.isPresent()) {
            Attendance attendance = existing.get();
            attendance.setStatus(request.getStatus());
            attendance.setReason(request.getReason());
            return mapper.toResponse(repository.save(attendance));
        }
        Attendance entity = buildAttendanceEntity(request, student, clazz, teacher, timeSlot);
        return mapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public List<AttendanceResponse> createBatch(BatchAttendanceRequest request) {
        clazzRepository.findById(request.getClassId())
                .orElseThrow(() -> new AppException(ErrorCode.CLASS_NOT_FOUND));
        teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new AppException(ErrorCode.TEACHER_NOT_FOUND));
        timeSlotRepository.findById(request.getTimeSlotId())
                .orElseThrow(() -> new AppException(ErrorCode.TIMESLOT_NOT_FOUND));

        if (request.getDate().isAfter(LocalDate.now())) {
            throw new AppException(ErrorCode.CANNOT_ATTEND_FUTURE_DATE);
        }

        Set<String> validStatuses = Set.of("PRESENT", "ABSENT_PERMITTED", "ABSENT_UNPERMITTED", "LATE");
        Clazz clazz = clazzRepository.getReferenceById(request.getClassId());
        Teacher teacher = teacherRepository.getReferenceById(request.getTeacherId());
        TimeSlot timeSlot = timeSlotRepository.findById(request.getTimeSlotId()).orElse(null);

        // Phase 1: Validate ALL items before saving any
        List<BatchAttendanceRequest.StudentAttendanceItem> items = request.getStudents();
        List<Student> students = new ArrayList<>(items.size());
        for (BatchAttendanceRequest.StudentAttendanceItem item : items) {
            if (!validStatuses.contains(item.getStatus())) {
                throw new AppException(ErrorCode.INVALID_ATTENDANCE_STATUS);
            }
            if ("ABSENT_PERMITTED".equals(item.getStatus()) && (item.getReason() == null || item.getReason().isBlank())) {
                throw new AppException(ErrorCode.REASON_REQUIRED_FOR_PERMITTED_ABSENCE);
            }
            Student student = studentRepository.findById(item.getStudentId())
                    .orElseThrow(() -> new AppException(ErrorCode.STUDENT_NOT_FOUND));
            if (!classSubscriptionRepository.existsByStudentIdAndClazzId(item.getStudentId(), request.getClassId())) {
                throw new AppException(ErrorCode.STUDENT_NOT_IN_CLASS);
            }
            students.add(student);
        }

        // Phase 2: Save all (upsert — update if exists, create if not)
        List<AttendanceResponse> results = new ArrayList<>(items.size());
        for (int i = 0; i < items.size(); i++) {
            BatchAttendanceRequest.StudentAttendanceItem item = items.get(i);
            Student student = students.get(i);

            Optional<Attendance> existing = repository.findByStudentIdAndClazzIdAndDateAndTimeSlotId(
                    item.getStudentId(), request.getClassId(), request.getDate(), request.getTimeSlotId());

            Attendance attendance;
            if (existing.isPresent()) {
                attendance = existing.get();
                attendance.setStatus(item.getStatus());
                attendance.setReason(item.getReason());
                if (timeSlot != null) {
                    attendance.setSession(timeSlot.getSession());
                }
            } else {
                attendance = Attendance.builder()
                        .student(student)
                        .clazz(clazz)
                        .teacher(teacher)
                        .timeSlot(timeSlot)
                        .date(request.getDate())
                        .session(timeSlot != null ? timeSlot.getSession() : "ALL_DAY")
                        .status(item.getStatus())
                        .reason(item.getReason())
                        .build();
            }

            results.add(mapper.toResponse(repository.save(attendance)));
        }
        return results;
    }

    @Override
    public List<AttendanceResponse> getByClassAndDate(Long classId, LocalDate date) {
        return repository.findByClazzIdAndDate(classId, date).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AttendanceResponse> getByStudentId(Long studentId) {
        return repository.findByStudentId(studentId).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AttendanceResponse update(Long id, AttendanceRequest request) {
        repository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ATTENDANCE_NOT_FOUND));
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new AppException(ErrorCode.STUDENT_NOT_FOUND));
        Clazz clazz = clazzRepository.findById(request.getClassId())
                .orElseThrow(() -> new AppException(ErrorCode.CLASS_NOT_FOUND));
        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new AppException(ErrorCode.TEACHER_NOT_FOUND));
        TimeSlot timeSlot = timeSlotRepository.findById(request.getTimeSlotId())
                .orElseThrow(() -> new AppException(ErrorCode.TIMESLOT_NOT_FOUND));
        validateAttendanceRequest(request, student.getId(), id);
        Attendance entity = buildAttendanceEntity(request, student, clazz, teacher, timeSlot);
        entity.setId(id);
        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public AttendanceStatsResponse getStudentStats(Long studentId, Long classId, LocalDate from, LocalDate to) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new AppException(ErrorCode.STUDENT_NOT_FOUND));
        Clazz clazz = clazzRepository.findById(classId)
                .orElseThrow(() -> new AppException(ErrorCode.CLASS_NOT_FOUND));

        List<Attendance> records = repository.findByStudentIdAndClazzIdAndDateBetween(studentId, classId, from, to);
        return buildStats(student, clazz, records);
    }

    @Override
    public List<AttendanceStatsResponse> getClassStats(Long classId, LocalDate from, LocalDate to) {
        Clazz clazz = clazzRepository.findById(classId)
                .orElseThrow(() -> new AppException(ErrorCode.CLASS_NOT_FOUND));

        List<ClassSubscription> subscriptions = classSubscriptionRepository.findByClazzId(classId);
        List<AttendanceStatsResponse> statsList = new ArrayList<>();

        for (ClassSubscription sub : subscriptions) {
            Student student = sub.getStudent();
            List<Attendance> records = repository.findByStudentIdAndClazzIdAndDateBetween(
                    student.getId(), classId, from, to);
            statsList.add(buildStats(student, clazz, records));
        }

        return statsList;
    }

    private AttendanceStatsResponse buildStats(Student student, Clazz clazz, List<Attendance> records) {
        int present = 0;
        int absentPermitted = 0;
        int absentUnpermitted = 0;
        int late = 0;

        for (Attendance a : records) {
            switch (a.getStatus()) {
                case "PRESENT" -> present++;
                case "ABSENT_PERMITTED" -> absentPermitted++;
                case "ABSENT_UNPERMITTED" -> absentUnpermitted++;
                case "LATE" -> late++;
            }
        }

        int total = records.size();
        double rate = total > 0 ? (double) (present + late) / total * 100 : 100.0;

        return AttendanceStatsResponse.builder()
                .studentId(student.getId())
                .studentName(student.getFullName())
                .classId(clazz.getId())
                .className(clazz.getName())
                .totalSessions(total)
                .presentCount(present)
                .absentPermittedCount(absentPermitted)
                .absentUnpermittedCount(absentUnpermitted)
                .lateCount(late)
                .attendanceRate(Math.round(rate * 100.0) / 100.0)
                .build();
    }

    private void validateAttendanceRequest(AttendanceRequest request, Long studentId, Long excludeId) {
        if (!classSubscriptionRepository.existsByStudentIdAndClazzId(studentId, request.getClassId())) {
            throw new AppException(ErrorCode.STUDENT_NOT_IN_CLASS);
        }
        if (request.getDate().isAfter(LocalDate.now())) {
            throw new AppException(ErrorCode.CANNOT_ATTEND_FUTURE_DATE);
        }

        Set<String> validStatuses = Set.of("PRESENT", "ABSENT_PERMITTED", "ABSENT_UNPERMITTED", "LATE");
        if (!validStatuses.contains(request.getStatus())) {
            throw new AppException(ErrorCode.INVALID_ATTENDANCE_STATUS);
        }
        if ("ABSENT_PERMITTED".equals(request.getStatus()) && (request.getReason() == null || request.getReason().isBlank())) {
            throw new AppException(ErrorCode.REASON_REQUIRED_FOR_PERMITTED_ABSENCE);
        }

        if (excludeId != null
                && repository.existsByStudentIdAndClazzIdAndDateAndTimeSlotIdAndIdNot(
                        studentId, request.getClassId(), request.getDate(), request.getTimeSlotId(), excludeId)) {
            throw new AppException(ErrorCode.ATTENDANCE_ALREADY_EXISTS);
        }
    }

    private Attendance buildAttendanceEntity(AttendanceRequest request, Student student,
                                             Clazz clazz, Teacher teacher, TimeSlot timeSlot) {
        return Attendance.builder()
                .student(student)
                .clazz(clazz)
                .teacher(teacher)
                .timeSlot(timeSlot)
                .date(request.getDate())
                .session(timeSlot != null ? timeSlot.getSession() : "ALL_DAY")
                .status(request.getStatus())
                .reason(request.getReason())
                .build();
    }
}
