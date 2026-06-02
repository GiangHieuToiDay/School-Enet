package com.education.fschool.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(9999, "Uncategorized error", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_KEY(1001, "Uncategorized error", HttpStatus.BAD_REQUEST),
    USER_EXISTED(1002, "User existed", HttpStatus.BAD_REQUEST),
    USERNAME_INVALID(1003, "Username must be at least {min} characters", HttpStatus.BAD_REQUEST),
    INVALID_PASSWORD(1004, "Password must be at least {min} characters", HttpStatus.BAD_REQUEST),
    USER_NOT_EXISTED(1005, "User not existed", HttpStatus.NOT_FOUND),
    UNAUTHENTICATED(1006, "Unauthenticated", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(1007, "You do not have permission", HttpStatus.FORBIDDEN),
    INVALID_DOB(1008, "Your age must be at least {min}", HttpStatus.BAD_REQUEST),
    INVALID_EMAIL(1009, "Invalid email address", HttpStatus.BAD_REQUEST),
    EMAIL_IS_REQUIRED(1009, "Email is required", HttpStatus.BAD_REQUEST),
    EMAIL_IS_EXIST(1010, "Email already exists", HttpStatus.BAD_REQUEST),
    CANOT_SEND_EMAIL(1011, "Can't send email", HttpStatus.BAD_REQUEST),
    USER_NOT_FOUND(1012, "User not found", HttpStatus.NOT_FOUND),
    INVALID_OTP(1013, "Invalid OTP", HttpStatus.BAD_REQUEST),
    CANNOT_CREATE_KEYCLOAK_USER(1014, "Can't create keycloak user", HttpStatus.BAD_REQUEST),
    SCHOOL_NOT_FOUND(1015, "School not found", HttpStatus.NOT_FOUND),
    PROFILE_ALREADY_EXISTS(1016, "Profile already exists", HttpStatus.BAD_REQUEST),
    INVALID_ROLE(1017, "Invalid user role for this operation", HttpStatus.BAD_REQUEST),
    SCHOOL_ALREADY_EXISTS(1018, "School with this name already exists at this address", HttpStatus.BAD_REQUEST),
    SUBJECT_ALREADY_EXISTS(1019, "Subject code already exists", HttpStatus.BAD_REQUEST),
    ACADEMIC_YEAR_ALREADY_EXISTS(1020, "Academic year name already exists", HttpStatus.BAD_REQUEST),
    STUDENT_ALREADY_IN_CLASS(1021, "Student is already enrolled in this class", HttpStatus.BAD_REQUEST),
    STUDENT_ALREADY_PASSED_SUBJECT(1022, "Student has already passed this subject", HttpStatus.BAD_REQUEST),
    CANNOT_ENTER_MARK_FUTURE_YEAR(1023, "Cannot enter marks for future academic years", HttpStatus.BAD_REQUEST),
    TEACHER_ALREADY_HOMEROOM(1024, "Teacher is already a homeroom teacher for another class", HttpStatus.BAD_REQUEST),
    CANNOT_CREATE_CLASS_FOR_PAST_YEAR(1025, "Cannot create class for a past academic year", HttpStatus.BAD_REQUEST),
    ;

    ErrorCode(int code, String message, HttpStatusCode statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }

    private final int code;
    private final String message;
    private final HttpStatusCode statusCode;
}
