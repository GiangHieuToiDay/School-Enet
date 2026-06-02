package com.education.fschool.service.impl;

import com.education.fschool.dto.request.SubjectRequest;
import com.education.fschool.dto.response.SubjectResponse;
import com.education.fschool.entity.School;
import com.education.fschool.entity.Subject;
import com.education.fschool.exception.AppException;
import com.education.fschool.exception.ErrorCode;
import com.education.fschool.mapper.SubjectMapper;
import com.education.fschool.repository.SchoolRepository;
import com.education.fschool.repository.SubjectRepository;
import com.education.fschool.service.SubjectService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SubjectServiceImpl implements SubjectService {

    SubjectRepository repository;
    SchoolRepository schoolRepository;
    SubjectMapper mapper;

    @Override
    public SubjectResponse create(SubjectRequest request) {
        if (repository.existsBySubjectCode(request.getSubjectCode())) {
            throw new AppException(ErrorCode.SUBJECT_ALREADY_EXISTS);
        }
        
        School school = schoolRepository.findById(request.getSchoolId())
                .orElseThrow(() -> new AppException(ErrorCode.SCHOOL_NOT_FOUND));

        Subject entity = mapper.toEntity(request);
        entity.setSchool(school);
        
        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public SubjectResponse getById(Long id) {
        return mapper.toResponse(repository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION)));
    }

    @Override
    public List<SubjectResponse> getAll() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }
}