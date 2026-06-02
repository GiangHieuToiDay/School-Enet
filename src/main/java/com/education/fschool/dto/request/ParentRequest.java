package com.education.fschool.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParentRequest {
    private String userId; // Keycloak UUID
    private String fullName;
    private String phone;
    private String email;
}