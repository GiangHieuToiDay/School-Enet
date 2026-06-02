package com.education.fschool.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherRequest {
    private String userId; // Keycloak UUID
    private Long schoolId;
    private String fullName;
    private String phone;
    private String email;
}