package com.education.fschool.mapper;

import com.education.fschool.dto.request.TimeSlotRequest;
import com.education.fschool.dto.response.TimeSlotResponse;
import com.education.fschool.entity.TimeSlot;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TimeSlotMapper {
    @Mapping(target = "schoolId", source = "school.id")
    @Mapping(target = "schoolName", source = "school.name")
    TimeSlotResponse toResponse(TimeSlot entity);

    TimeSlot toEntity(TimeSlotRequest request);
}