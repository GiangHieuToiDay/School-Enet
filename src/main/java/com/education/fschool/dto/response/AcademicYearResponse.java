package com.education.fschool.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AcademicYearResponse {
    private Long id;
    private String yearName;
    private Integer startYear;
    private Integer endYear;
    private String status;
}