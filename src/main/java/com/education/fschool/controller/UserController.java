package com.education.fschool.controller;

import com.education.fschool.dto.request.UserRequest;
import com.education.fschool.dto.request.VerifyRequest;
import com.education.fschool.dto.response.ApiResponse;
import com.education.fschool.dto.response.UserResponse;
import com.education.fschool.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserController {

    UserService userService;

    @PostMapping("/register")
    public ApiResponse<UserResponse> createUser(@RequestBody UserRequest request) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.createUser(request))
                .build();
    }

    @PostMapping("/verify")
    public ApiResponse<UserResponse> verifyUser(@RequestBody VerifyRequest request) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.verifyUser(request.getEmail(), request.getOtp()))
                .build();
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<UserResponse> getUser(@PathVariable String userId) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.getUser(userId))
                .build();
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ApiResponse<java.util.List<UserResponse>> getAllUsers() {
        return ApiResponse.<java.util.List<UserResponse>>builder()
                .result(userService.getAllUsers())
                .build();
    }
}