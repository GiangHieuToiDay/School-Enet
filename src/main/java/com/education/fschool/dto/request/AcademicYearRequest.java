package com.education.fschool.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AcademicYearRequest {
    private String yearName;
    private Integer startYear;
    private Integer endYear;
    private String status;
}