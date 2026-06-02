package com.education.fschool.mapper;

import com.education.fschool.dto.request.AcademicYearRequest;
import com.education.fschool.dto.response.AcademicYearResponse;
import com.education.fschool.entity.AcademicYear;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AcademicYearMapper {
    AcademicYear toEntity(AcademicYearRequest request);
    AcademicYearResponse toResponse(AcademicYear entity);
}