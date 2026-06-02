package com.education.fschool.mapper;

import com.education.fschool.dto.response.TeacherClassSubjectResponse;
import com.education.fschool.entity.TeacherClassSubject;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TeacherClassSubjectMapper {
    @Mapping(target = "teacherId", source = "teacher.id")
    @Mapping(target = "teacherName", source = "teacher.fullName")
    @Mapping(target = "classId", source = "clazz.id")
    @Mapping(target = "className", source = "clazz.name")
    @Mapping(target = "subjectId", source = "subject.id")
    @Mapping(target = "subjectName", source = "subject.name")
    TeacherClassSubjectResponse toResponse(TeacherClassSubject entity);
}