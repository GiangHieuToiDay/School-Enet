package com.education.fschool.dto.request;

import lombok.*;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimeSlotRequest {
    private Long schoolId;
    private Integer slotNumber;
    private String session;
    private LocalTime startTime;
    private LocalTime endTime;
}