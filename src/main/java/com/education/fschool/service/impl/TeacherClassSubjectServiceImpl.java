package com.education.fschool.service.impl;

import com.education.fschool.dto.request.TeacherClassSubjectRequest;
import com.education.fschool.dto.response.TeacherClassSubjectResponse;
import com.education.fschool.entity.*;
import com.education.fschool.exception.AppException;
import com.education.fschool.exception.ErrorCode;
import com.education.fschool.mapper.TeacherClassSubjectMapper;
import com.education.fschool.repository.*;
import com.education.fschool.service.TeacherClassSubjectService;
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
public class TeacherClassSubjectServiceImpl implements TeacherClassSubjectService {

    TeacherClassSubjectRepository repository;
    TeacherRepository teacherRepository;
    ClazzRepository clazzRepository;
    SubjectRepository subjectRepository;
    TeacherClassSubjectMapper mapper;

    @Override
    @Transactional
    public TeacherClassSubjectResponse assign(TeacherClassSubjectRequest request) {
        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new AppException(ErrorCode.TEACHER_NOT_FOUND));
        Clazz clazz = clazzRepository.findById(request.getClassId())
                .orElseThrow(() -> new AppException(ErrorCode.CLASS_NOT_FOUND));
        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new AppException(ErrorCode.SUBJECT_NOT_FOUND));

        if (!teacher.getSchool().getId().equals(clazz.getSchool().getId())) {
            throw new AppException(ErrorCode.TEACHER_NOT_IN_SAME_SCHOOL);
        }
        if (!subject.getSchool().getId().equals(clazz.getSchool().getId())) {
            throw new AppException(ErrorCode.SUBJECT_NOT_IN_SAME_SCHOOL);
        }
        if (!"ACTIVE".equals(clazz.getStatus())) {
            throw new AppException(ErrorCode.CLASS_NOT_ACTIVE);
        }
        if (repository.existsByClazzIdAndSubjectId(request.getClassId(), request.getSubjectId())) {
            throw new AppException(ErrorCode.SUBJECT_ALREADY_ASSIGNED_IN_CLASS);
        }
        if (repository.existsByTeacherIdAndClazzIdAndSubjectId(request.getTeacherId(), request.getClassId(), request.getSubjectId())) {
            throw new AppException(ErrorCode.ASSIGNMENT_ALREADY_EXISTS);
        }

        TeacherClassSubject entity = TeacherClassSubject.builder()
                .teacher(teacher)
                .clazz(clazz)
                .subject(subject)
                .build();

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public List<TeacherClassSubjectResponse> getAll() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<TeacherClassSubjectResponse> getByClassId(Long classId) {
        return repository.findByClazzId(classId).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<TeacherClassSubjectResponse> getByTeacherId(Long teacherId) {
        return repository.findByTeacherId(teacherId).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        TeacherClassSubject entity = repository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ASSIGNMENT_NOT_FOUND));
        repository.delete(entity);
    }
}
