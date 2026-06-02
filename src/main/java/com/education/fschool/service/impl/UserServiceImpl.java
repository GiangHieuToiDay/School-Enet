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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;


@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults( level = AccessLevel.PRIVATE, makeFinal = true)
public class UserServiceImpl implements UserService {

    UserRepository userRepository;
    KeyCloakService keyCloakService;
    UserMapper userMapper;
    MailService mailService;
    PasswordEncoder passwordEncoder;

    // Temporary cache for passwords during OTP verification (5 min window)
    // Key = email, Value = original plaintext password (for Keycloak creation)
    private final Map<String, String> pendingPasswords = new ConcurrentHashMap<>();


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

        // Store original password in memory cache for Keycloak creation during verify
        pendingPasswords.put(userRequest.getEmail(), userRequest.getPassword());

        User user = userMapper.toEntity(userRequest);
        user.setId("TEMP_" + UUID.randomUUID().toString()); // Temporary ID
        user.setVerificationCode(token6Digits);
        user.setVerified(false);
        user.setOtpCreatedAt(LocalDateTime.now());
        // password is @Transient — not persisted to DB, only kept in cache

        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse verifyUser(String email, String otp) {
        User userLocal = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        if (userLocal.isVerified()) {
            throw new AppException(ErrorCode.USER_EXISTED);
        }

        if (!otp.equals(userLocal.getVerificationCode())) {
            throw new AppException(ErrorCode.INVALID_OTP);
        }

        if (userLocal.getOtpCreatedAt() != null &&
                Duration.between(userLocal.getOtpCreatedAt(), LocalDateTime.now()).toMinutes() > 5) {
            throw new AppException(ErrorCode.OTP_EXPIRED);
        }

        // Retrieve password from cache instead of DB
        String plainPassword = pendingPasswords.remove(email);
        if (plainPassword == null) {
            log.error("Password not found in cache for email: {}. OTP may have expired or session was lost.", email);
            throw new AppException(ErrorCode.INVALID_OTP);
        }

        // 1. Create user in Keycloak (Keycloak will still handle roles which map to our permissions)
        UserRequest kcRequest = UserRequest.builder()
                .username(userLocal.getEmail())
                .email(userLocal.getEmail())
                .password(plainPassword)
                .permissions(userLocal.getPermissions())
                .build();
        
        String keycloakId;
        try {
            keycloakId = keyCloakService.createUserByKeyCloak(kcRequest);
        } catch (Exception e) {
            log.error("Failed to create Keycloak user: {}", e.getMessage());
            throw new AppException(ErrorCode.CANNOT_CREATE_KEYCLOAK_USER);
        }

        // 2. Update local database with compensation logic
        try {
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
        } catch (Exception e) {
            log.error("Failed to save user to local DB after Keycloak creation. Rolling back Keycloak user: {}", keycloakId);
            try {
                keyCloakService.deleteUser(keycloakId);
            } catch (Exception kcEx) {
                log.error("Failed to delete zombie Keycloak user: {}", keycloakId, kcEx);
            }
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }
    }

    @Override
    public UserResponse updateUser(UserRequest userRequest) {
        throw new UnsupportedOperationException("User update is not yet implemented");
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
