package com.education.fschool.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceStatsResponse {
    private Long studentId;
    private String studentName;
    private Long classId;
    private String className;
    private int totalSessions;
    private int presentCount;
    private int absentPermittedCount;
    private int absentUnpermittedCount;
    private int lateCount;
    private double attendanceRate;
}
