package com.education.fschool.mapper;

import com.education.fschool.dto.request.TeacherRequest;
import com.education.fschool.dto.response.TeacherResponse;
import com.education.fschool.entity.Teacher;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TeacherMapper {
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "username", source = "user.username")
    @Mapping(target = "schoolId", source = "school.id")
    @Mapping(target = "schoolName", source = "school.name")
    TeacherResponse toResponse(Teacher entity);

    Teacher toEntity(TeacherRequest request);
}