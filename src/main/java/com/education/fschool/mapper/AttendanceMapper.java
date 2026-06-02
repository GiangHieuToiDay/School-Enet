package com.education.fschool.mapper;

import com.education.fschool.dto.request.AttendanceRequest;
import com.education.fschool.dto.response.AttendanceResponse;
import com.education.fschool.entity.Attendance;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AttendanceMapper {
    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", source = "student.fullName")
    @Mapping(target = "classId", source = "clazz.id")
    @Mapping(target = "className", source = "clazz.name")
    @Mapping(target = "teacherId", source = "teacher.id")
    @Mapping(target = "teacherName", source = "teacher.fullName")
    @Mapping(target = "timeSlotId", source = "timeSlot.id")
    @Mapping(target = "slotNumber", source = "timeSlot.slotNumber")
    @Mapping(target = "timeSlotSession", source = "timeSlot.session")
    AttendanceResponse toResponse(Attendance entity);

    Attendance toEntity(AttendanceRequest request);
}