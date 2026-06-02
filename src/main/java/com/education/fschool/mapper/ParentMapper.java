package com.education.fschool.mapper;

import com.education.fschool.dto.request.ParentRequest;
import com.education.fschool.dto.response.ParentResponse;
import com.education.fschool.entity.Parent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ParentMapper {
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "username", source = "user.username")
    ParentResponse toResponse(Parent entity);

    Parent toEntity(ParentRequest request);
}