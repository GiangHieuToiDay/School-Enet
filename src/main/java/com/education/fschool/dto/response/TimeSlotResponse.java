package com.education.fschool.dto.response;

import lombok.*;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimeSlotResponse {
    private Long id;
    private Long schoolId;
    private String schoolName;
    private Integer slotNumber;
    private String session;
    private LocalTime startTime;
    private LocalTime endTime;
}