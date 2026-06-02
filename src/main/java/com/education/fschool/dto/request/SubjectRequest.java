package com.education.fschool.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubjectRequest {
    private Long schoolId;
    private String subjectCode;
    private String name;
    private Integer grade;
}