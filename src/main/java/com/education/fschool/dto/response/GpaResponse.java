package com.education.fschool.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GpaResponse {
    private Long studentId;
    private String studentName;
    private Long academicYearId;
    private String academicYearName;
    private Integer semester;
    private List<SubjectGpa> subjects;
    private BigDecimal overallGpa;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SubjectGpa {
        private Long subjectId;
        private String subjectName;
        private BigDecimal gpa;
    }
}
