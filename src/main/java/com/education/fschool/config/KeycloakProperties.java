package com.education.fschool.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties(prefix = "keycloak")
@Component
@Data
public class KeycloakProperties {
    private String serverUrl;
    private String realm;
    private String adminClientId;
    private String adminUsername;
    private String adminPassword;
}
