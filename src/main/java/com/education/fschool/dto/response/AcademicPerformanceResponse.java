package com.education.fschool.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AcademicPerformanceResponse {
    private Long studentId;
    private String studentName;
    private Long academicYearId;
    private String academicYearName;
    private Integer semester;
    private BigDecimal overallGpa;
    private String academicRank;
    private List<SubjectPerformance> subjects;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SubjectPerformance {
        private Long subjectId;
        private String subjectName;
        private BigDecimal gpa;
    }
}
