package com.education.fschool.dto.response;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private Long classId;
    private String className;
    private Long teacherId;
    private String teacherName;
    private Long timeSlotId;
    private Integer slotNumber;
    private String timeSlotSession;
    private LocalDate date;
    private String session;
    private String status;
    private String reason;
    private LocalDateTime createdAt;
}