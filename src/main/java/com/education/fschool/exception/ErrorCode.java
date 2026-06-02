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
    OTP_EXPIRED(1015, "OTP has expired. Please request a new verification code", HttpStatus.BAD_REQUEST),
    SCHOOL_NOT_FOUND(1016, "School not found", HttpStatus.NOT_FOUND),
    PROFILE_ALREADY_EXISTS(1017, "Profile already exists", HttpStatus.BAD_REQUEST),
    INVALID_ROLE(1018, "Invalid user role for this operation", HttpStatus.BAD_REQUEST),
    SCHOOL_ALREADY_EXISTS(1019, "School with this name already exists at this address", HttpStatus.BAD_REQUEST),
    SUBJECT_ALREADY_EXISTS(1020, "Subject code already exists", HttpStatus.BAD_REQUEST),
    ACADEMIC_YEAR_ALREADY_EXISTS(1021, "Academic year name already exists", HttpStatus.BAD_REQUEST),
    STUDENT_ALREADY_IN_CLASS(1022, "Student is already enrolled in this class", HttpStatus.BAD_REQUEST),
    STUDENT_ALREADY_PASSED_SUBJECT(1023, "Student has already passed this subject", HttpStatus.BAD_REQUEST),
    CANNOT_ENTER_MARK_FUTURE_YEAR(1024, "Cannot enter marks for future academic years", HttpStatus.BAD_REQUEST),
    TEACHER_ALREADY_HOMEROOM(1025, "Teacher is already a homeroom teacher for another class", HttpStatus.BAD_REQUEST),
    CANNOT_CREATE_CLASS_FOR_PAST_YEAR(1026, "Cannot create class for a past academic year", HttpStatus.BAD_REQUEST),

    // ─── Entity Not Found ───
    PARENT_NOT_FOUND(1027, "Parent not found", HttpStatus.NOT_FOUND),
    STUDENT_NOT_FOUND(1028, "Student not found", HttpStatus.NOT_FOUND),
    TEACHER_NOT_FOUND(1029, "Teacher not found", HttpStatus.NOT_FOUND),
    ACADEMIC_YEAR_NOT_FOUND(1030, "Academic year not found", HttpStatus.NOT_FOUND),
    CLASS_NOT_FOUND(1031, "Class not found", HttpStatus.NOT_FOUND),
    SUBJECT_NOT_FOUND(1032, "Subject not found", HttpStatus.NOT_FOUND),
    TIMESLOT_NOT_FOUND(1033, "Time slot not found", HttpStatus.NOT_FOUND),
    MARK_NOT_FOUND(1034, "Mark not found", HttpStatus.NOT_FOUND),
    ATTENDANCE_NOT_FOUND(1035, "Attendance record not found", HttpStatus.NOT_FOUND),
    ASSIGNMENT_NOT_FOUND(1036, "Teaching assignment not found", HttpStatus.NOT_FOUND),
    SCHEDULE_NOT_FOUND(1037, "Schedule not found", HttpStatus.NOT_FOUND),

    // ─── TimeSlot ───
    TIMESLOT_ALREADY_EXISTS(1040, "Time slot already exists for this school and session", HttpStatus.BAD_REQUEST),
    TIMESLOT_IN_USE(1041, "Cannot delete time slot that is being used in schedules or attendance", HttpStatus.BAD_REQUEST),
    INVALID_TIME_RANGE(1042, "Start time must be before end time", HttpStatus.BAD_REQUEST),
    INVALID_SESSION(1043, "Session must be MORNING or AFTERNOON", HttpStatus.BAD_REQUEST),

    // ─── TeacherClassSubject ───
    TEACHER_NOT_IN_SAME_SCHOOL(1050, "Teacher does not belong to the same school as the class", HttpStatus.BAD_REQUEST),
    SUBJECT_NOT_IN_SAME_SCHOOL(1051, "Subject does not belong to the same school as the class", HttpStatus.BAD_REQUEST),
    SUBJECT_ALREADY_ASSIGNED_IN_CLASS(1052, "This subject already has a teacher assigned in this class", HttpStatus.BAD_REQUEST),
    ASSIGNMENT_ALREADY_EXISTS(1053, "This teaching assignment already exists", HttpStatus.BAD_REQUEST),
    CLASS_NOT_ACTIVE(1054, "Cannot perform this operation on an inactive class", HttpStatus.BAD_REQUEST),

    // ─── Schedule ───
    SCHEDULE_TEACHER_CONFLICT(1060, "Teacher already has a class at this day and time slot", HttpStatus.BAD_REQUEST),
    SCHEDULE_CLASS_CONFLICT(1061, "Class already has a subject at this day and time slot", HttpStatus.BAD_REQUEST),
    SCHEDULE_ROOM_CONFLICT(1062, "Room is already occupied at this day and time slot", HttpStatus.BAD_REQUEST),
    TEACHER_NOT_ASSIGNED_TO_SUBJECT(1063, "Teacher is not assigned to teach this subject for this class", HttpStatus.BAD_REQUEST),
    INVALID_DAY_OF_WEEK(1064, "Day of week must be between 2 (Monday) and 8 (Sunday)", HttpStatus.BAD_REQUEST),

    // ─── Mark ───
    INVALID_SCORE(1070, "Score must be between 0.0 and 10.0", HttpStatus.BAD_REQUEST),
    INVALID_MARK_TYPE(1071, "Mark type must be one of: ORAL, FIFTEEN_MIN, ONE_PERIOD, MID_TERM, FINAL_TERM", HttpStatus.BAD_REQUEST),
    INVALID_SEMESTER(1072, "Semester must be 1 or 2", HttpStatus.BAD_REQUEST),
    STUDENT_NOT_IN_CLASS(1073, "Student is not enrolled in this class", HttpStatus.BAD_REQUEST),
    FINAL_MARK_ALREADY_EXISTS(1074, "Final term mark already exists for this student, subject, semester and year", HttpStatus.BAD_REQUEST),

    // ─── Attendance ───
    ATTENDANCE_ALREADY_EXISTS(1080, "Attendance already recorded for this student at this date and time slot", HttpStatus.BAD_REQUEST),
    CANNOT_ATTEND_FUTURE_DATE(1081, "Cannot record attendance for future dates", HttpStatus.BAD_REQUEST),
    INVALID_ATTENDANCE_STATUS(1082, "Status must be one of: PRESENT, ABSENT_PERMITTED, ABSENT_UNPERMITTED, LATE", HttpStatus.BAD_REQUEST),
    REASON_REQUIRED_FOR_PERMITTED_ABSENCE(1083, "Reason is required when status is ABSENT_PERMITTED", HttpStatus.BAD_REQUEST),

    // ─── ParentStudent ───
    PARENT_STUDENT_ALREADY_LINKED(1090, "Parent and student are already linked", HttpStatus.BAD_REQUEST),
    PARENT_STUDENT_NOT_LINKED(1091, "Parent and student are not linked", HttpStatus.NOT_FOUND),
    CANNOT_UNLINK_PRIMARY_PARENT(1092, "Cannot unlink primary parent. Reassign primary to another parent first", HttpStatus.BAD_REQUEST),
    INVALID_RELATIONSHIP(1093, "Relationship must be one of: FATHER, MOTHER, GUARDIAN, OTHER", HttpStatus.BAD_REQUEST),

    // ─── Conduct ───
    CONDUCT_NOT_FOUND(1100, "Conduct record not found", HttpStatus.NOT_FOUND),
    CONDUCT_ALREADY_EXISTS(1101, "Conduct record already exists for this student, year and semester", HttpStatus.BAD_REQUEST),
    INVALID_CONDUCT_GRADE(1102, "Conduct grade must be one of: TỐT, KHÁ, TRUNG_BÌNH, YẾU", HttpStatus.BAD_REQUEST),
    TEACHER_NOT_HOMEROOM(1103, "Only homeroom teacher can grade conduct", HttpStatus.BAD_REQUEST),

    // ─── Auth / Login ───
    INVALID_CREDENTIALS(1104, "Invalid username or password", HttpStatus.UNAUTHORIZED),
    LOGOUT_FAILED(1105, "Logout failed", HttpStatus.BAD_REQUEST),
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
