package com.education.fschool.mapper;

import com.education.fschool.dto.request.StudentRequest;
import com.education.fschool.dto.response.StudentResponse;
import com.education.fschool.entity.Student;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StudentMapper {
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "schoolId", source = "school.id")
    @Mapping(target = "schoolName", source = "school.name")
    StudentResponse toResponse(Student entity);

    Student toEntity(StudentRequest request);
}