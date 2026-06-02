package com.education.fschool.service.impl;

import com.education.fschool.dto.request.UserRequest;
import com.education.fschool.dto.response.UserResponse;
import com.education.fschool.entity.User;
import com.education.fschool.exception.AppException;
import com.education.fschool.exception.ErrorCode;
import com.education.fschool.mapper.UserMapper;
import com.education.fschool.repository.UserRepository;
import com.education.fschool.service.KeyCloakService;
import com.education.fschool.service.MailService;
import com.education.fschool.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults( level = AccessLevel.PRIVATE, makeFinal = true)
public class UserServiceImpl implements UserService {

    UserRepository userRepository;
    KeyCloakService keyCloakService;
    UserMapper userMapper;
    MailService mailService;


    @Override
    @Transactional
    public UserResponse createUser(UserRequest userRequest) {
        // Ensure username is same as email if not provided
        if (userRequest.getUsername() == null || userRequest.getUsername().isEmpty()) {
            userRequest.setUsername(userRequest.getEmail());
        }

        if (userRepository.existsByEmail(userRequest.getEmail())) {
            throw new AppException(ErrorCode.EMAIL_IS_EXIST);
        }
        if (userRepository.existsByUsername(userRequest.getUsername())) {
            throw new AppException(ErrorCode.USER_EXISTED);
        }

        SecureRandom random = new SecureRandom();
        int otpCode = 100000 + random.nextInt(900000);
        String token6Digits = String.valueOf(otpCode);

        String htmlRegister = """
                                <h2>Verify account</h2>
                                <p>Your verification code is:</p>
                                <h1 style="font-size: 24px; color: #24292e; letter-spacing: 2px;">""" + token6Digits + """
                                </h1>
                                <p>This code will expire in 5 minutes. Please do not share this code with anyone.</p>
                                """;
        mailService.sendMail(userRequest.getEmail(), "Verify Account", htmlRegister);

        User user = userMapper.toEntity(userRequest);
        user.setId("TEMP_" + UUID.randomUUID().toString()); // Temporary ID
        user.setVerificationCode(token6Digits);
        user.setVerified(false);

        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse verifyUser(String email, String otp) {
        User userLocal = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        if (userLocal.isVerified()) {
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }

        if (!otp.equals(userLocal.getVerificationCode())) {
            throw new AppException(ErrorCode.INVALID_OTP);
        }

        // 1. Create user in Keycloak (Keycloak will still handle roles which map to our permissions)
        UserRequest kcRequest = UserRequest.builder()
                .username(userLocal.getEmail())
                .email(userLocal.getEmail())
                .password(userLocal.getPassword())
                .permissions(userLocal.getPermissions())
                .build();
        
        String keycloakId;
        try {
            keycloakId = keyCloakService.createUserByKeyCloak(kcRequest);
        } catch (Exception e) {
            log.error("Failed to create Keycloak user: {}", e.getMessage());
            throw new AppException(ErrorCode.CANNOT_CREATE_KEYCLOAK_USER);
        }

        // 2. Update local database
        userRepository.delete(userLocal);
        userRepository.flush();

        User verifiedUser = User.builder()
                .id(keycloakId)
                .username(userLocal.getEmail())
                .email(userLocal.getEmail())
                .permissions(userLocal.getPermissions())
                .verified(true)
                .build();

        return userMapper.toResponse(userRepository.save(verifiedUser));
    }

    @Override
    public UserResponse updateUser(UserRequest userRequest) {
        return null;
    }

    @Override
    @Transactional
    public void deleteUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        if (!userId.startsWith("TEMP_")) {
            try {
                keyCloakService.deleteUser(userId);
            } catch (Exception e) {
                log.error("Failed to delete user from Keycloak: {}", e.getMessage());
            }
        }
        userRepository.delete(user);
    }

    @Override
    public UserResponse getUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        return userMapper.toResponse(user);
    }

    @Override
    public java.util.List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .collect(java.util.stream.Collectors.toList());
    }
}
