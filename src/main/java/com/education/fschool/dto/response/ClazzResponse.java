package com.education.fschool.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClazzResponse {
    private Long id;
    private Long schoolId;
    private String schoolName;
    private Long academicYearId;
    private String academicYearName;
    private Long homeroomTeacherId;
    private String homeroomTeacherName;
    private String name;
    private Integer grade;
    private String status;
}