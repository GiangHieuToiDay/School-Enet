package com.education.fschool.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScheduleRequest {
    private Long classId;
    private Long subjectId;
    private Long teacherId;
    private Long timeSlotId;
    private Integer dayOfWeek;
    private String roomName;
}