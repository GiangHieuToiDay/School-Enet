package com.education.fschool.mapper;

import com.education.fschool.dto.request.ClassSubscriptionRequest;
import com.education.fschool.dto.response.ClassSubscriptionResponse;
import com.education.fschool.entity.ClassSubscription;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ClassSubscriptionMapper {
    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", source = "student.fullName")
    @Mapping(target = "classId", source = "clazz.id")
    @Mapping(target = "className", source = "clazz.name")
    ClassSubscriptionResponse toResponse(ClassSubscription entity);

    ClassSubscription toEntity(ClassSubscriptionRequest request);
}