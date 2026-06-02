package com.education.fschool.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRequest {
    private String id; // Keycloak UUID
    private String username;
    private String email;
    private java.util.Set<String> permissions;
    private String password;
    private String verificationCode;
}