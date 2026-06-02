package com.education.fschool.mapper;

import com.education.fschool.dto.request.ConductRequest;
import com.education.fschool.dto.response.ConductResponse;
import com.education.fschool.entity.Conduct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ConductMapper {
    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", source = "student.fullName")
    @Mapping(target = "academicYearId", source = "academicYear.id")
    @Mapping(target = "academicYearName", source = "academicYear.yearName")
    @Mapping(target = "teacherId", source = "teacher.id")
    @Mapping(target = "teacherName", source = "teacher.fullName")
    ConductResponse toResponse(Conduct entity);

    Conduct toEntity(ConductRequest request);
}
