package com.education.fschool.service.impl;

import com.education.fschool.dto.request.ParentRequest;
import com.education.fschool.dto.response.ParentResponse;
import com.education.fschool.entity.Parent;
import com.education.fschool.entity.User;
import com.education.fschool.exception.AppException;
import com.education.fschool.exception.ErrorCode;
import com.education.fschool.mapper.ParentMapper;
import com.education.fschool.repository.ParentRepository;
import com.education.fschool.repository.UserRepository;
import com.education.fschool.service.KeyCloakService;
import com.education.fschool.service.ParentService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ParentServiceImpl implements ParentService {

    ParentRepository parentRepository;
    UserRepository userRepository;
    ParentMapper parentMapper;
    KeyCloakService keyCloakService;

    @Override
    @Transactional
    public ParentResponse createProfile(ParentRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        // Auto-assign permission and sync to Keycloak
        if (user.getPermissions() == null) {
            user.setPermissions(new HashSet<>());
        }
        
        if (!user.getPermissions().contains("USER_PARENT")) {
            user.getPermissions().add("USER_PARENT");
            userRepository.save(user);
            keyCloakService.asignRole(user.getId(), "USER_PARENT");
        }

        if (parentRepository.findByUserId(user.getId()).isPresent()) {
            throw new AppException(ErrorCode.PROFILE_ALREADY_EXISTS);
        }

        Parent parent = parentMapper.toEntity(request);
        parent.setUser(user);
        parent.setEmail(user.getEmail());

        return parentMapper.toResponse(parentRepository.save(parent));
    }

    @Override
    public ParentResponse getProfile(Long id) {
        Parent parent = parentRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION));
        return parentMapper.toResponse(parent);
    }

    @Override
    @Transactional
    public ParentResponse updateProfile(Long id, ParentRequest request) {
        Parent parent = parentRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION));

        parent.setFullName(request.getFullName());
        parent.setPhone(request.getPhone());

        return parentMapper.toResponse(parentRepository.save(parent));
    }

    @Override
    public void deleteProfile(Long id) {
        if (!parentRepository.existsById(id)) {
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }
        parentRepository.deleteById(id);
    }

    @Override
    public List<ParentResponse> getAllParents() {
        return parentRepository.findAll().stream()
                .map(parentMapper::toResponse)
                .collect(Collectors.toList());
    }
}