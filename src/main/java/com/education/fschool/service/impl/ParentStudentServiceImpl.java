package com.education.fschool.service.impl;

import com.education.fschool.dto.request.ParentStudentRequest;
import com.education.fschool.dto.response.ParentStudentResponse;
import com.education.fschool.entity.*;
import com.education.fschool.exception.AppException;
import com.education.fschool.exception.ErrorCode;
import com.education.fschool.mapper.ParentStudentMapper;
import com.education.fschool.repository.*;
import com.education.fschool.service.ParentStudentService;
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
public class ParentStudentServiceImpl implements ParentStudentService {

    ParentStudentRepository repository;
    ParentRepository parentRepository;
    StudentRepository studentRepository;
    ParentStudentMapper mapper;

    @Override
    @Transactional
    public ParentStudentResponse link(ParentStudentRequest request) {
        Parent parent = parentRepository.findById(request.getParentId())
                .orElseThrow(() -> new AppException(ErrorCode.PARENT_NOT_FOUND));
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new AppException(ErrorCode.STUDENT_NOT_FOUND));

        ParentStudent.ParentStudentId id = new ParentStudent.ParentStudentId(request.getParentId(), request.getStudentId());
        if (repository.existsById(id)) {
            throw new AppException(ErrorCode.PARENT_STUDENT_ALREADY_LINKED);
        }

        Set<String> validRelationships = Set.of("FATHER", "MOTHER", "GUARDIAN", "OTHER");
        if (request.getRelationship() != null && !validRelationships.contains(request.getRelationship())) {
            throw new AppException(ErrorCode.INVALID_RELATIONSHIP);
        }

        boolean isPrimary;
        long existingLinks = repository.countByStudentId(request.getStudentId());

        if (existingLinks == 0) {
            isPrimary = true;
        } else if (Boolean.TRUE.equals(request.getIsPrimary())) {
            repository.findByStudentIdAndIsPrimary(request.getStudentId(), true)
                    .ifPresent(ps -> {
                        ps.setIsPrimary(false);
                        repository.save(ps);
                    });
            isPrimary = true;
        } else {
            isPrimary = false;
        }

        ParentStudent entity = ParentStudent.builder()
                .id(id)
                .parent(parent)
                .student(student)
                .relationship(request.getRelationship())
                .isPrimary(isPrimary)
                .build();

        return mapper.toResponse(repository.save(entity));
    }

    @Override
    @Transactional
    public void unlink(Long parentId, Long studentId) {
        ParentStudent.ParentStudentId id = new ParentStudent.ParentStudentId(parentId, studentId);
        ParentStudent entity = repository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PARENT_STUDENT_NOT_LINKED));

        long totalLinks = repository.countByStudentId(studentId);

        if (totalLinks > 1 && Boolean.TRUE.equals(entity.getIsPrimary())) {
            throw new AppException(ErrorCode.CANNOT_UNLINK_PRIMARY_PARENT);
        }

        repository.delete(entity);
    }

    @Override
    public List<ParentStudentResponse> getByParentId(Long parentId) {
        return repository.findByParentId(parentId).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ParentStudentResponse> getByStudentId(Long studentId) {
        return repository.findByStudentId(studentId).stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ParentStudentResponse update(ParentStudentRequest request) {
        ParentStudent.ParentStudentId id = new ParentStudent.ParentStudentId(request.getParentId(), request.getStudentId());
        ParentStudent entity = repository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PARENT_STUDENT_NOT_LINKED));

        Set<String> validRelationships = Set.of("FATHER", "MOTHER", "GUARDIAN", "OTHER");
        if (request.getRelationship() != null && !validRelationships.contains(request.getRelationship())) {
            throw new AppException(ErrorCode.INVALID_RELATIONSHIP);
        }

        if (request.getRelationship() != null) {
            entity.setRelationship(request.getRelationship());
        }

        if (Boolean.TRUE.equals(request.getIsPrimary())) {
            repository.findByStudentIdAndIsPrimary(request.getStudentId(), true)
                    .ifPresent(ps -> {
                        if (!ps.getId().equals(id)) {
                            ps.setIsPrimary(false);
                            repository.save(ps);
                        }
                    });
            entity.setIsPrimary(true);
        }

        return mapper.toResponse(repository.save(entity));
    }
}
