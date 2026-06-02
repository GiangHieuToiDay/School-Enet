package com.education.fschool.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParentStudentRequest {
    private Long parentId;
    private Long studentId;
    private String relationship;
    private Boolean isPrimary;
}