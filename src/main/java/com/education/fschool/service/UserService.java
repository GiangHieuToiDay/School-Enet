package com.education.fschool.service;

import com.education.fschool.dto.request.UserRequest;
import com.education.fschool.dto.response.UserResponse;

import java.util.UUID;

public interface UserService {

    public UserResponse createUser(UserRequest userRequest);
    public UserResponse verifyUser(String email, String otp);
    public UserResponse updateUser(UserRequest userRequest);
    void deleteUser(String userId);
    UserResponse getUser(String userId);
    java.util.List<UserResponse> getAllUsers();
}
