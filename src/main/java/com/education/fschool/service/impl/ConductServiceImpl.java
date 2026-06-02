package com.education.fschool.service.impl;

import com.education.fschool.dto.request.ConductRequest;
import com.education.fschool.dto.response.ConductResponse;
import com.education.fschool.entity.*;
import com.education.fschool.exception.AppException;
import com.education.fschool.exception.ErrorCode;
import com.education.fschool.mapper.ConductMapper;
import com.education.fschool.repository.*;
import com.education.fschool.service.ConductService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConductServiceImpl implements ConductService {

    ConductRepository repository;
    StudentRepository studentRepository;
    AcademicYearRepository academicYearRepository;
    TeacherRepository teacherRepository;
    ClazzRepository clazzRepository;
    ClassSubscriptionRepository classSubscriptionRepository;
    ConductMapper mapper;

    private static final Set<String> VALID_GRADES = Set.of("TỐT", "KHÁ", "TRUNG_BÌNH", "YẾU");

    @Override
    @Transactional
    public ConductResponse create(ConductRequest request) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new AppException(ErrorCode.STUDENT_NOT_FOUND));
        AcademicYear academicYear = academicYearRepository.findById(request.getAcademicYearId())
                .orElseThrow(() -> new AppException(ErrorCode.ACADEMIC_YEAR_NOT_FOUND));
        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new AppException(ErrorCode.TEACHER_NOT_FOUND));
        Clazz homeroomClass = validateConductRequest(request, student.getId());
        Conduct entity = buildConductEntity(request, student, academicYear, teacher);
        return mapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public ConductResponse update(Long id, ConductRequest request) {
        Conduct existing = repository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CONDUCT_NOT_FOUND));
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new AppException(ErrorCode.STUDENT_NOT_FOUND));
        AcademicYear academicYear = academicYearRepository.findById(request.getAcademicYearId())
                .orElseThrow(() -> new AppException(ErrorCode.ACADEMIC_YEAR_NOT_FOUND));
        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new AppException(ErrorCode.TEACHER_NOT_FOUND));
        validateConductRequest(request, student.getId());
        Conduct entity = buildConductEntity(request, student, academicYear, teacher);
        entity.setId(id);
        entity.setCreatedAt(existing.getCreatedAt());
        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public ConductResponse getById(Long id) {
        return mapper.toResponse(repository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CONDUCT_NOT_FOUND)));
    }

    @Override
    public List<ConductResponse> getByStudentId(Long studentId) {
        return repository.findByStudentId(studentId).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ConductResponse> getByStudentAndAcademicYear(Long studentId, Long academicYearId) {
        return repository.findByStudentIdAndAcademicYearId(studentId, academicYearId).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ConductResponse getByStudentAndAcademicYearAndSemester(Long studentId, Long academicYearId, Integer semester) {
        return mapper.toResponse(repository
                .findByStudentIdAndAcademicYearIdAndSemester(studentId, academicYearId, semester)
                .orElseThrow(() -> new AppException(ErrorCode.CONDUCT_NOT_FOUND)));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Conduct entity = repository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CONDUCT_NOT_FOUND));
        repository.delete(entity);
    }

    private Clazz validateConductRequest(ConductRequest request, Long studentId) {
        if (request.getSemester() != 1 && request.getSemester() != 2) {
            throw new AppException(ErrorCode.INVALID_SEMESTER);
        }

        if (!VALID_GRADES.contains(request.getGrade())) {
            throw new AppException(ErrorCode.INVALID_CONDUCT_GRADE);
        }

        Clazz homeroomClass = clazzRepository.findByHomeroomTeacherId(request.getTeacherId())
                .orElseThrow(() -> new AppException(ErrorCode.TEACHER_NOT_HOMEROOM));

        if (!classSubscriptionRepository.existsByStudentIdAndClazzId(studentId, homeroomClass.getId())) {
            throw new AppException(ErrorCode.TEACHER_NOT_HOMEROOM);
        }

        if (repository.existsByStudentIdAndAcademicYearIdAndSemester(
                studentId, request.getAcademicYearId(), request.getSemester())) {
            throw new AppException(ErrorCode.CONDUCT_ALREADY_EXISTS);
        }

        return homeroomClass;
    }

    private Conduct buildConductEntity(ConductRequest request, Student student,
                                        AcademicYear academicYear, Teacher teacher) {
        return Conduct.builder()
                .student(student)
                .academicYear(academicYear)
                .teacher(teacher)
                .semester(request.getSemester())
                .grade(request.getGrade())
                .note(request.getNote())
                .build();
    }
}
