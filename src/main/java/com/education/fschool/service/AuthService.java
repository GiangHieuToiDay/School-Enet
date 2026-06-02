package com.education.fschool.service;

import com.education.fschool.dto.request.LoginRequest;
import com.education.fschool.dto.request.LogoutRequest;
import com.education.fschool.dto.response.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    void logout(LogoutRequest request);
}
