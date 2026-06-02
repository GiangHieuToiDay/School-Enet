package com.education.fschool.mapper;

import com.education.fschool.dto.request.ScheduleRequest;
import com.education.fschool.dto.response.ScheduleResponse;
import com.education.fschool.entity.Schedule;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ScheduleMapper {
    @Mapping(target = "classId", source = "clazz.id")
    @Mapping(target = "className", source = "clazz.name")
    @Mapping(target = "subjectId", source = "subject.id")
    @Mapping(target = "subjectName", source = "subject.name")
    @Mapping(target = "teacherId", source = "teacher.id")
    @Mapping(target = "teacherName", source = "teacher.fullName")
    @Mapping(target = "timeSlotId", source = "timeSlot.id")
    @Mapping(target = "slotNumber", source = "timeSlot.slotNumber")
    @Mapping(target = "session", source = "timeSlot.session")
    @Mapping(target = "startTime", source = "timeSlot.startTime")
    @Mapping(target = "endTime", source = "timeSlot.endTime")
    ScheduleResponse toResponse(Schedule entity);

    Schedule toEntity(ScheduleRequest request);
}