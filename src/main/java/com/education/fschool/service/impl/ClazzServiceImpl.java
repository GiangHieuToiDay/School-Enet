package com.education.fschool.service.impl;

import com.education.fschool.dto.request.ClazzRequest;
import com.education.fschool.dto.response.ClazzResponse;
import com.education.fschool.entity.*;
import com.education.fschool.exception.AppException;
import com.education.fschool.exception.ErrorCode;
import com.education.fschool.mapper.ClazzMapper;
import com.education.fschool.repository.*;
import com.education.fschool.service.ClazzService;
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
public class ClazzServiceImpl implements ClazzService {

    ClazzRepository repository;
    SchoolRepository schoolRepository;
    AcademicYearRepository academicYearRepository;
    TeacherRepository teacherRepository;
    StudentRepository studentRepository;
    ClassSubscriptionRepository classSubscriptionRepository;
    ClazzMapper mapper;

    @Override
    @Transactional
    public ClazzResponse create(ClazzRequest request) {
        if (repository.existsByNameAndSchoolIdAndAcademicYearId(request.getName(), request.getSchoolId(), request.getAcademicYearId())) {
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION); // TODO: Add CLASS_ALREADY_EXISTS code
        }

        School school = schoolRepository.findById(request.getSchoolId())
                .orElseThrow(() -> new AppException(ErrorCode.SCHOOL_NOT_FOUND));
        
        AcademicYear academicYear = academicYearRepository.findById(request.getAcademicYearId())
                .orElseThrow(() -> new AppException(ErrorCode.ACADEMIC_YEAR_NOT_FOUND));

        // Logic: Cannot create class for past academic year
        if (academicYear.getStartYear() != null) {
            int currentYear = java.time.LocalDate.now().getYear();
            if (academicYear.getStartYear() < currentYear - 1) {
                throw new AppException(ErrorCode.CANNOT_CREATE_CLASS_FOR_PAST_YEAR);
            }
        }

        Teacher teacher = null;
        if (request.getHomeroomTeacherId() != null) {
            // Check if teacher is already a homeroom teacher
            if (repository.findByHomeroomTeacherId(request.getHomeroomTeacherId()).isPresent()) {
                throw new AppException(ErrorCode.TEACHER_ALREADY_HOMEROOM);
            }
            teacher = teacherRepository.findById(request.getHomeroomTeacherId())
                    .orElseThrow(() -> new AppException(ErrorCode.TEACHER_NOT_FOUND));
        }

        Clazz entity = mapper.toEntity(request);
        entity.setSchool(school);
        entity.setAcademicYear(academicYear);
        entity.setHomeroomTeacher(teacher);

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public ClazzResponse getById(Long id) {
        return mapper.toResponse(repository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CLASS_NOT_FOUND)));
    }

    @Override
    public List<ClazzResponse> getAll() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Clazz clazz = repository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CLASS_NOT_FOUND));

        // Logic: If students are already enrolled, we only set status to INACTIVE
        if (classSubscriptionRepository.existsByClazzId(id)) {
            clazz.setStatus("INACTIVE");
            repository.save(clazz);
        } else {
            // If it's a completely empty class that was created by mistake, we can hard delete
            repository.delete(clazz);
        }
    }

    @Override
    @Transactional
    public void addStudentToClass(Long classId, Long studentId) {
        Clazz clazz = repository.findById(classId)
                .orElseThrow(() -> new AppException(ErrorCode.CLASS_NOT_FOUND));
        
        enrollSingleStudent(clazz, studentId);
    }

    @Override
    @Transactional
    public void addStudentsToClass(Long classId, List<Long> studentIds) {
        Clazz clazz = repository.findById(classId)
                .orElseThrow(() -> new AppException(ErrorCode.CLASS_NOT_FOUND));

        for (Long studentId : studentIds) {
            enrollSingleStudent(clazz, studentId);
        }
    }

    private void enrollSingleStudent(Clazz clazz, Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new AppException(ErrorCode.STUDENT_NOT_FOUND));

        // 1. Check if student already in class
        if (classSubscriptionRepository.existsByStudentIdAndClazzId(studentId, clazz.getId())) {
            throw new AppException(ErrorCode.STUDENT_ALREADY_IN_CLASS);
        }

        // 2. Logic: If student already passed this subject
        // For now, let's assume we check for any FINAL_TERM mark >= 5.0 for the subject (if applicable)
        // Note: We'd need to know which Subject this Class belongs to. 
        // In your current DB, Clazz doesn't have subject_id. Let's assume it's checked by Business Logic or add it later.
        
        ClassSubscription subscription = ClassSubscription.builder()
                .clazz(clazz)
                .student(student)
                .status("ACTIVE")
                .build();

        classSubscriptionRepository.save(subscription);
    }

    @Override
    @Transactional
    public void assignHomeroomTeacher(Long classId, Long teacherId) {
        Clazz clazz = repository.findById(classId)
                .orElseThrow(() -> new AppException(ErrorCode.CLASS_NOT_FOUND));

        // 1. Check if teacher is already a homeroom teacher for another class
        repository.findByHomeroomTeacherId(teacherId).ifPresent(existingClass -> {
            if (!existingClass.getId().equals(classId)) {
                throw new AppException(ErrorCode.TEACHER_ALREADY_HOMEROOM);
            }
        });

        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new AppException(ErrorCode.TEACHER_NOT_FOUND));

        // 2. Assign teacher
        clazz.setHomeroomTeacher(teacher);
        repository.save(clazz);
    }
}