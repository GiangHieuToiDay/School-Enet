package com.education.fschool.mapper;

import com.education.fschool.dto.request.SchoolRequest;
import com.education.fschool.dto.response.SchoolResponse;
import com.education.fschool.entity.School;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SchoolMapper {
    School toEntity(SchoolRequest request);
    SchoolResponse toResponse(School entity);
}