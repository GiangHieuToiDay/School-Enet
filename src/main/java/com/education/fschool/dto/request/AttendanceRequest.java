package com.education.fschool.dto.request;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceRequest {
    private Long studentId;
    private Long classId;
    private Long teacherId;
    private Long timeSlotId;
    private LocalDate date;
    private String status;
    private String reason;
}