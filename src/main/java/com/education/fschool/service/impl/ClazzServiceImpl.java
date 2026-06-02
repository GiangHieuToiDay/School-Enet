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
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION); // Could add CLASS_ALREADY_EXISTS
        }

        School school = schoolRepository.findById(request.getSchoolId())
                .orElseThrow(() -> new AppException(ErrorCode.SCHOOL_NOT_FOUND));
        
        AcademicYear academicYear = academicYearRepository.findById(request.getAcademicYearId())
                .orElseThrow(() -> new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION));

        // Logic: Cannot create class for past academic year
        try {
            int startYear = Integer.parseInt(academicYear.getYearName().substring(0, 4));
            int currentYear = java.time.LocalDate.now().getYear();
            if (startYear < currentYear - 1) { // Allowing current and immediate previous (for mid-year entries)
                throw new AppException(ErrorCode.CANNOT_CREATE_CLASS_FOR_PAST_YEAR);
            }
        } catch (Exception e) {
            if (e instanceof AppException) throw (AppException) e;
            // Ignore parsing errors or handle as needed
        }

        Teacher teacher = null;
        if (request.getHomeroomTeacherId() != null) {
            // Check if teacher is already a homeroom teacher
            if (repository.findByHomeroomTeacherId(request.getHomeroomTeacherId()).isPresent()) {
                throw new AppException(ErrorCode.TEACHER_ALREADY_HOMEROOM);
            }
            teacher = teacherRepository.findById(request.getHomeroomTeacherId())
                    .orElseThrow(() -> new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION));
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
                .orElseThrow(() -> new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION)));
    }

    @Override
    public List<ClazzResponse> getAll() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    @Transactional
    public void addStudentToClass(Long classId, Long studentId) {
        Clazz clazz = repository.findById(classId)
                .orElseThrow(() -> new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION));
        
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION));

        // 1. Check if student already in class
        if (classSubscriptionRepository.existsByStudentIdAndClazzId(studentId, classId)) {
            throw new AppException(ErrorCode.STUDENT_ALREADY_IN_CLASS);
        }

        // 2. Logic: If student already passed this subject (simplified check for now)
        // In a real system, you'd check 'Marks' for this student and the subject of this class.
        // For now, we assume simple enrollment.

        ClassSubscription subscription = ClassSubscription.builder()
                .clazz(clazz)
                .student(student)
                .status("ACTIVE")
                .build();

        classSubscriptionRepository.save(subscription);
    }
}