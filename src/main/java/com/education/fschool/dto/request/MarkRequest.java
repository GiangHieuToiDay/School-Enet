package com.education.fschool.dto.request;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarkRequest {
    private Long studentId;
    private Long subjectId;
    private Long teacherId;
    private Long academicYearId;
    private Long classId;
    private Integer semester;
    private String markType;
    private BigDecimal score;
}