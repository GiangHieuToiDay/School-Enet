package com.education.fschool.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarkResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private Long subjectId;
    private String subjectName;
    private Long teacherId;
    private String teacherName;
    private Long academicYearId;
    private String academicYearName;
    private Long classId;
    private String className;
    private Integer semester;
    private String markType;
    private BigDecimal score;
    private Integer multiplier;
    private LocalDateTime createdAt;
}