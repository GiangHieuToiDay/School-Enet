package com.education.fschool.dto.response;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentResponse {
    private Long id;
    private String userId;
    private String email;
    private Long schoolId;
    private String schoolName;
    private String studentCode;
    private String fullName;
    private LocalDate dob;
    private String gender;
    private String address;
    private String status;
}