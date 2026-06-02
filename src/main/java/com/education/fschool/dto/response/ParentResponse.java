package com.education.fschool.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParentResponse {
    private Long id;
    private String userId;
    private String username;
    private String fullName;
    private String phone;
    private String email;
}