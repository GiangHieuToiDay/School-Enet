package com.education.fschool.dto.request;

import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BatchAttendanceRequest {
    private Long classId;
    private Long teacherId;
    private Long timeSlotId;
    private LocalDate date;
    private List<StudentAttendanceItem> students;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StudentAttendanceItem {
        private Long studentId;
        private String status;
        private String reason;
    }
}
