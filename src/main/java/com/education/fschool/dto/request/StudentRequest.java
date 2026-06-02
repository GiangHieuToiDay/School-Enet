package com.education.fschool.dto.request;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentRequest {
    private String userId; // Keycloak UUID
    private Long schoolId;
    private String email;
    private String studentCode;
    private String fullName;
    private LocalDate dob;
    private String gender;
    private String address;
    private String status;
}