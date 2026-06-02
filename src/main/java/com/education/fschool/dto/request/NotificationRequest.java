package com.education.fschool.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationRequest {
    private String senderId;
    private String title;
    private String content;
    private String type;
    private Long schoolId;
    private Long classId;
    private Long studentId;
}