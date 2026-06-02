package com.education.fschool.mapper;

import com.education.fschool.dto.request.MarkRequest;
import com.education.fschool.dto.response.MarkResponse;
import com.education.fschool.entity.Mark;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MarkMapper {
    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", source = "student.fullName")
    @Mapping(target = "subjectId", source = "subject.id")
    @Mapping(target = "subjectName", source = "subject.name")
    @Mapping(target = "teacherId", source = "teacher.id")
    @Mapping(target = "teacherName", source = "teacher.fullName")
    @Mapping(target = "academicYearId", source = "academicYear.id")
    @Mapping(target = "academicYearName", source = "academicYear.yearName")
    @Mapping(target = "classId", source = "clazz.id")
    @Mapping(target = "className", source = "clazz.name")
    MarkResponse toResponse(Mark entity);

    Mark toEntity(MarkRequest request);
}