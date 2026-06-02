package com.education.fschool.mapper;

import com.education.fschool.dto.request.SubjectRequest;
import com.education.fschool.dto.response.SubjectResponse;
import com.education.fschool.entity.Subject;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SubjectMapper {
    @Mapping(target = "schoolId", source = "school.id")
    @Mapping(target = "schoolName", source = "school.name")
    SubjectResponse toResponse(Subject entity);

    Subject toEntity(SubjectRequest request);
}