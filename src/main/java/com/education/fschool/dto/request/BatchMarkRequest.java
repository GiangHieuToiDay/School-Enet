package com.education.fschool.dto.request;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BatchMarkRequest {
    private Long classId;
    private Long subjectId;
    private Long teacherId;
    private Long academicYearId;
    private Integer semester;
    private String markType;
    private List<StudentScoreItem> scores;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StudentScoreItem {
        private Long studentId;
        private BigDecimal score;
    }
}
