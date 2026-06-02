package com.education.fschool.service.impl;

import com.education.fschool.dto.request.StudentRequest;
import com.education.fschool.dto.response.StudentResponse;
import com.education.fschool.entity.School;
import com.education.fschool.entity.Student;
import com.education.fschool.entity.User;
import com.education.fschool.exception.AppException;
import com.education.fschool.exception.ErrorCode;
import com.education.fschool.mapper.StudentMapper;
import com.education.fschool.repository.SchoolRepository;
import com.education.fschool.repository.StudentRepository;
import com.education.fschool.repository.UserRepository;
import com.education.fschool.service.KeyCloakService;
import com.education.fschool.service.StudentService;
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
public class StudentServiceImpl implements StudentService {

    StudentRepository studentRepository;
    SchoolRepository schoolRepository;
    UserRepository userRepository;
    StudentMapper studentMapper;
    KeyCloakService keyCloakService;

    @Override
    @Transactional
    public StudentResponse createProfile(StudentRequest request) {
        User user = null;
        if (request.getUserId() != null) {
            user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

            // Auto-assign permission and sync to Keycloak
            if (user.getPermissions() == null) {
                user.setPermissions(new HashSet<>());
            }
            
            if (!user.getPermissions().contains("USER_STUDENT")) {
                user.getPermissions().add("USER_STUDENT");
                userRepository.save(user);
                keyCloakService.asignRole(user.getId(), "USER_STUDENT");
            }

            if (studentRepository.findByUserId(user.getId()).isPresent()) {
                throw new AppException(ErrorCode.PROFILE_ALREADY_EXISTS);
            }
        }

        School school = schoolRepository.findById(request.getSchoolId())
                .orElseThrow(() -> new AppException(ErrorCode.SCHOOL_NOT_FOUND));

        Student student = studentMapper.toEntity(request);
        student.setUser(user);
        student.setSchool(school);
        
        // If user is linked, use verified email
        if (user != null) {
            student.setEmail(user.getEmail());
        }

        return studentMapper.toResponse(studentRepository.save(student));
    }

    @Override
    public StudentResponse getProfile(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION));
        return studentMapper.toResponse(student);
    }

    @Override
    @Transactional
    public StudentResponse updateProfile(Long id, StudentRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION));

        student.setFullName(request.getFullName());
        student.setDob(request.getDob());
        student.setGender(request.getGender());
        student.setAddress(request.getAddress());
        student.setStatus(request.getStatus());

        if (request.getSchoolId() != null) {
            School school = schoolRepository.findById(request.getSchoolId())
                    .orElseThrow(() -> new AppException(ErrorCode.SCHOOL_NOT_FOUND));
            student.setSchool(school);
        }

        return studentMapper.toResponse(studentRepository.save(student));
    }

    @Override
    public void deleteProfile(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }
        studentRepository.deleteById(id);
    }

    @Override
    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(studentMapper::toResponse)
                .collect(Collectors.toList());
    }
}