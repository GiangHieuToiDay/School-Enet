package com.education.fschool.service.impl;

import com.education.fschool.config.KeycloakProperties;
import com.education.fschool.dto.request.LoginRequest;
import com.education.fschool.dto.request.LogoutRequest;
import com.education.fschool.dto.response.LoginResponse;
import com.education.fschool.exception.AppException;
import com.education.fschool.exception.ErrorCode;
import com.education.fschool.service.AuthService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class AuthServiceImpl implements AuthService {

    RestTemplate restTemplate;
    KeycloakProperties keycloakProperties;

    @Override
    public LoginResponse login(LoginRequest request) {
        String tokenUrl = keycloakProperties.getServerUrl()
                + "/realms/" + keycloakProperties.getRealm()
                + "/protocol/openid-connect/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);


        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "password");
        body.add("client_id", keycloakProperties.getClientId());
        body.add("client_secret", keycloakProperties.getClientSecret());
        body.add("username", request.getUsername());
        body.add("password", request.getPassword());

        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(body, headers);

        log.info("1. TOKEN URL: {}", tokenUrl);
        log.info("2. BODY DATA: {}", body);
        log.info("3. HTTP ENTITY: {}", entity);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    tokenUrl, HttpMethod.POST, entity, Map.class);

            log.info("4.............................: {}", response);

            Map<String, Object> tokenResponse = response.getBody();

            return LoginResponse.builder()
                    .accessToken((String) tokenResponse.get("access_token"))
                    .refreshToken((String) tokenResponse.get("refresh_token"))
                    .expiresIn((int) tokenResponse.get("expires_in"))
                    .tokenType((String) tokenResponse.get("token_type"))
                    .scope((String) tokenResponse.get("scope"))
                    .build();

        } catch (HttpClientErrorException e) {
            log.error("5. KEYCLOAK ERROR BODY: {}", e.getResponseBodyAsString());
            throw new AppException(ErrorCode.INVALID_CREDENTIALS);
        }
    }

    @Override
    public void logout(LogoutRequest request) {
        String logoutUrl = keycloakProperties.getServerUrl()
                + "/realms/" + keycloakProperties.getRealm()
                + "/protocol/openid-connect/logout";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("client_id", "my-app");
        body.add("client_secret", System.getenv("KEYCLOAK_CLIENT_SECRET"));
        body.add("refresh_token", request.getRefreshToken());

        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(body, headers);

        try {
            restTemplate.exchange(logoutUrl, HttpMethod.POST, entity, Void.class);
        } catch (HttpClientErrorException e) {
            throw new AppException(ErrorCode.LOGOUT_FAILED);
        }
    }
}
