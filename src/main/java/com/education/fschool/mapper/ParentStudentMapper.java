package com.education.fschool.mapper;

import com.education.fschool.dto.response.ParentStudentResponse;
import com.education.fschool.entity.ParentStudent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ParentStudentMapper {
    @Mapping(target = "parentId", source = "parent.id")
    @Mapping(target = "parentName", source = "parent.fullName")
    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", source = "student.fullName")
    ParentStudentResponse toResponse(ParentStudent entity);
}