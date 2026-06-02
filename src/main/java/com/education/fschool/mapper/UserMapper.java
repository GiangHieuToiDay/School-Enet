package com.education.fschool.mapper;

import com.education.fschool.dto.request.UserRequest;
import com.education.fschool.dto.response.UserResponse;
import com.education.fschool.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User toEntity(UserRequest request);
    UserResponse toResponse(User entity);
}