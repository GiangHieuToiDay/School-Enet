package com.education.fschool.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConductRequest {
    private Long studentId;
    private Long academicYearId;
    private Long teacherId;
    private Integer semester;
    private String grade;
    private String note;
}
