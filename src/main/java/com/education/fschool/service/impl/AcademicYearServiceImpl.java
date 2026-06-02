package com.education.fschool.service.impl;

import com.education.fschool.dto.request.AcademicYearRequest;
import com.education.fschool.dto.response.AcademicYearResponse;
import com.education.fschool.entity.AcademicYear;
import com.education.fschool.exception.AppException;
import com.education.fschool.exception.ErrorCode;
import com.education.fschool.mapper.AcademicYearMapper;
import com.education.fschool.repository.AcademicYearRepository;
import com.education.fschool.service.AcademicYearService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AcademicYearServiceImpl implements AcademicYearService {

    AcademicYearRepository repository;
    AcademicYearMapper mapper;

    @Override
    public AcademicYearResponse create(AcademicYearRequest request) {
        if (repository.existsByYearName(request.getYearName())) {
            throw new AppException(ErrorCode.ACADEMIC_YEAR_ALREADY_EXISTS);
        }
        AcademicYear entity = mapper.toEntity(request);
        return mapper.toResponse(repository.save(entity));
    }

    @Override
    public AcademicYearResponse getById(Long id) {
        return mapper.toResponse(repository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ACADEMIC_YEAR_NOT_FOUND)));
    }

    @Override
    public List<AcademicYearResponse> getAll() {
        return repository.findAll().stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }
}