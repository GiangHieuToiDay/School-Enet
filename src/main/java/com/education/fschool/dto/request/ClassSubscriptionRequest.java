package com.education.fschool.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClassSubscriptionRequest {
    private Long studentId;
    private Long classId;
    private String status;
}