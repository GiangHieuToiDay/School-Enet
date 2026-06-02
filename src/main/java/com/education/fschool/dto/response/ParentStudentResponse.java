package com.education.fschool.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParentStudentResponse {
    private Long parentId;
    private String parentName;
    private Long studentId;
    private String studentName;
    private String relationship;
    private Boolean isPrimary;
}