package com.education.fschool.mapper;

import com.education.fschool.dto.request.NotificationRequest;
import com.education.fschool.dto.response.NotificationResponse;
import com.education.fschool.entity.Notification;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface NotificationMapper {
    @Mapping(target = "senderId", source = "sender.id")
    @Mapping(target = "senderName", source = "sender.username")
    @Mapping(target = "schoolId", source = "school.id")
    @Mapping(target = "schoolName", source = "school.name")
    @Mapping(target = "classId", source = "clazz.id")
    @Mapping(target = "className", source = "clazz.name")
    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", source = "student.fullName")
    NotificationResponse toResponse(Notification entity);

    Notification toEntity(NotificationRequest request);
}