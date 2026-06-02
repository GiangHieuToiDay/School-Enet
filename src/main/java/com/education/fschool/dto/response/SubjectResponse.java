package com.education.fschool.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubjectResponse {
    private Long id;
    private Long schoolId;
    private String schoolName;
    private String subjectCode;
    private String name;
    private Integer grade;
}