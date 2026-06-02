package com.education.fschool.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConductResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private Long academicYearId;
    private String academicYearName;
    private Long teacherId;
    private String teacherName;
    private Integer semester;
    private String grade;
    private String note;
    private LocalDateTime createdAt;
}
