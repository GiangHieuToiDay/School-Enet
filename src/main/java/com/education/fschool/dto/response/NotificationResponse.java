package com.education.fschool.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationResponse {
    private Long id;
    private String senderId;
    private String senderName;
    private String title;
    private String content;
    private String type;
    private Long schoolId;
    private String schoolName;
    private Long classId;
    private String className;
    private Long studentId;
    private String studentName;
    private LocalDateTime createdAt;
}