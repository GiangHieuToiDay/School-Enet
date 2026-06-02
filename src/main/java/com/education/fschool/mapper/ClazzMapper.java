package com.education.fschool.mapper;

import com.education.fschool.dto.request.ClazzRequest;
import com.education.fschool.dto.response.ClazzResponse;
import com.education.fschool.entity.Clazz;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ClazzMapper {
    @Mapping(target = "schoolId", source = "school.id")
    @Mapping(target = "schoolName", source = "school.name")
    @Mapping(target = "academicYearId", source = "academicYear.id")
    @Mapping(target = "academicYearName", source = "academicYear.yearName")
    @Mapping(target = "homeroomTeacherId", source = "homeroomTeacher.id")
    @Mapping(target = "homeroomTeacherName", source = "homeroomTeacher.fullName")
    ClazzResponse toResponse(Clazz entity);

    Clazz toEntity(ClazzRequest request);
}