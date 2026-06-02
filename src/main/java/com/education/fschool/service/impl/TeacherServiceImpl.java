package com.education.fschool.service.impl;

import com.education.fschool.dto.request.TeacherRequest;
import com.education.fschool.dto.response.TeacherResponse;
import com.education.fschool.entity.School;
import com.education.fschool.entity.Teacher;
import com.education.fschool.entity.User;
import com.education.fschool.exception.AppException;
import com.education.fschool.exception.ErrorCode;
import com.education.fschool.mapper.TeacherMapper;
import com.education.fschool.repository.SchoolRepository;
import com.education.fschool.repository.TeacherRepository;
import com.education.fschool.repository.UserRepository;
import com.education.fschool.service.KeyCloakService;
import com.education.fschool.service.TeacherService;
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
public class TeacherServiceImpl implements TeacherService {

    TeacherRepository teacherRepository;
    UserRepository userRepository;
    SchoolRepository schoolRepository;
    TeacherMapper teacherMapper;
    KeyCloakService keyCloakService;

    @Override
    @Transactional
    public TeacherResponse createProfile(TeacherRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        // Auto-assign permission and sync to Keycloak
        if (user.getPermissions() == null) {
            user.setPermissions(new HashSet<>());
        }
        
        if (!user.getPermissions().contains("USER_TEACHER")) {
            user.getPermissions().add("USER_TEACHER");
            userRepository.save(user);
            keyCloakService.asignRole(user.getId(), "USER_TEACHER");
        }

        if (teacherRepository.findByUserId(user.getId()).isPresent()) {
            throw new AppException(ErrorCode.PROFILE_ALREADY_EXISTS);
        }

        School school = schoolRepository.findById(request.getSchoolId())
                .orElseThrow(() -> new AppException(ErrorCode.SCHOOL_NOT_FOUND));

        Teacher teacher = teacherMapper.toEntity(request);
        teacher.setUser(user);
        teacher.setSchool(school);
        teacher.setEmail(user.getEmail());

        return teacherMapper.toResponse(teacherRepository.save(teacher));
    }

    @Override
    public TeacherResponse getProfile(Long id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION));
        return teacherMapper.toResponse(teacher);
    }

    @Override
    @Transactional
    public TeacherResponse updateProfile(Long id, TeacherRequest request) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION));

        teacher.setFullName(request.getFullName());
        teacher.setPhone(request.getPhone());

        if (request.getSchoolId() != null) {
            School school = schoolRepository.findById(request.getSchoolId())
                    .orElseThrow(() -> new AppException(ErrorCode.SCHOOL_NOT_FOUND));
            teacher.setSchool(school);
        }

        return teacherMapper.toResponse(teacherRepository.save(teacher));
    }

    @Override
    public void deleteProfile(Long id) {
        if (!teacherRepository.existsById(id)) {
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }
        teacherRepository.deleteById(id);
    }

    @Override
    public List<TeacherResponse> getAllTeachers() {
        return teacherRepository.findAll().stream()
                .map(teacherMapper::toResponse)
                .collect(Collectors.toList());
    }
}