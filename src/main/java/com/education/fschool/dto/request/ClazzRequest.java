package com.education.fschool.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClazzRequest {
    private Long schoolId;
    private Long academicYearId;
    private Long homeroomTeacherId;
    private String name;
    private Integer grade;
    private String status;
}