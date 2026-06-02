package com.education.fschool.config;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class KeycloakConfig {

//    // Lấy các cấu hình từ file application.yml
//    @Value("${keycloak.server-url}")
//    private String serverUrl;
//
//    @Value("${keycloak.realm}")
//    private String realm;
//
//    @Value("${keycloak.admin-client-id}")
//    private String clientId;
//
//    @Value("${keycloak.admin-username}")
//    private String username;
//
//    @Value("${keycloak.admin-password}")
//    private String password;
    KeycloakProperties properties;

    /**
     * Khởi tạo Bean Keycloak - đây là bộ SDK giúp mình điều khiển Keycloak bằng code Java
     */
    @Bean
    public Keycloak keycloak() {
        return KeycloakBuilder.builder()
                .serverUrl(properties.getServerUrl())
                .realm("master") // Login vào realm master để lấy quyền Admin hệ thống
                .clientId(properties.getAdminClientId())
                .username(properties.getAdminUsername())
                .password(properties.getAdminPassword())
                .build();
    }
}
