package com.education.fschool.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @Column(length = 50) // Keycloak UUID is typically 36 chars, 50 is safe
    private String id;

    @Column(unique = true, nullable = false, length = 50)
    private String username;

    @Column(unique = true, length = 100)
    private String email;

    @Column(length = 100)
    private String password;

    @Column
    private String verificationCode;

    private boolean verified;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_permissions", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "permission")
    private java.util.Set<String> permissions; // e.g., "TEACHER_PROFILE", "PARENT_PROFILE", "ADMIN_ACCESS"
}
