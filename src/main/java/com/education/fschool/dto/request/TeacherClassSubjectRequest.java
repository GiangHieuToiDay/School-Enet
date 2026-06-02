package com.education.fschool.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherClassSubjectRequest {
    private Long teacherId;
    private Long classId;
    private Long subjectId;
}