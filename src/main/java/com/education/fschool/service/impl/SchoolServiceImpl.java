package com.education.fschool.service.impl;

import com.education.fschool.dto.request.SchoolRequest;
import com.education.fschool.dto.response.SchoolResponse;
import com.education.fschool.entity.School;
import com.education.fschool.exception.AppException;
import com.education.fschool.exception.ErrorCode;
import com.education.fschool.mapper.SchoolMapper;
import com.education.fschool.repository.SchoolRepository;
import com.education.fschool.service.SchoolService;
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
public class SchoolServiceImpl implements SchoolService {

    SchoolRepository schoolRepository;
    SchoolMapper schoolMapper;

    @Override
    @Transactional
    public SchoolResponse createSchool(SchoolRequest request) {
        if (schoolRepository.existsByNameAndAddress(request.getName(), request.getAddress())) {
            throw new AppException(ErrorCode.SCHOOL_ALREADY_EXISTS);
        }
        School school = schoolMapper.toEntity(request);
        return schoolMapper.toResponse(schoolRepository.save(school));
    }

    @Override
    public SchoolResponse getSchool(Long id) {
        School school = schoolRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.SCHOOL_NOT_FOUND));
        return schoolMapper.toResponse(school);
    }

    @Override
    @Transactional
    public SchoolResponse updateSchool(Long id, SchoolRequest request) {
        School school = schoolRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.SCHOOL_NOT_FOUND));

        // Check for duplicates if name or address is changing
        if (!school.getName().equals(request.getName()) || !school.getAddress().equals(request.getAddress())) {
            if (schoolRepository.existsByNameAndAddress(request.getName(), request.getAddress())) {
                throw new AppException(ErrorCode.SCHOOL_ALREADY_EXISTS);
            }
        }

        school.setName(request.getName());
        school.setAddress(request.getAddress());
        school.setPhone(request.getPhone());

        return schoolMapper.toResponse(schoolRepository.save(school));
    }

    @Override
    @Transactional
    public void deleteSchool(Long id) {
        if (!schoolRepository.existsById(id)) {
            throw new AppException(ErrorCode.SCHOOL_NOT_FOUND);
        }
        schoolRepository.deleteById(id);
    }

    @Override
    public List<SchoolResponse> getAllSchools() {
        return schoolRepository.findAll().stream()
                .map(schoolMapper::toResponse)
                .collect(Collectors.toList());
    }
}