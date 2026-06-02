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
    private LocalDate date;
    private String session;
    private String status;
    private String reason;
}