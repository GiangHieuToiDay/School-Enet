package com.education.fschool.dto.response;

import lombok.*;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScheduleResponse {
    private Long id;
    private Long classId;
    private String className;
    private Long subjectId;
    private String subjectName;
    private Long teacherId;
    private String teacherName;
    private Long timeSlotId;
    private Integer slotNumber;
    private String session;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer dayOfWeek;
    private String roomName;
}