package com.education.fschool.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherResponse {
    private Long id;
    private String userId;
    private String username;
    private Long schoolId;
    private String schoolName;
    private String fullName;
    private String phone;
    private String email;
}