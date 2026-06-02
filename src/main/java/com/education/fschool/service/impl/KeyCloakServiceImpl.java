package com.education.fschool.service.impl;

import com.education.fschool.config.KeycloakProperties;
import com.education.fschool.dto.request.UserRequest;
import com.education.fschool.service.KeyCloakService;
import jakarta.ws.rs.core.Response;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.CreatedResponseUtil;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;


@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults( level = AccessLevel.PRIVATE, makeFinal = true)
public class KeyCloakServiceImpl implements KeyCloakService {

    KeycloakProperties properties;
    Keycloak keycloak;

    @Override
    public void createRole(String roleName) {
        RoleRepresentation role = new RoleRepresentation();
        role.setName(roleName);

        keycloak.realm(properties.getRealm())
                .roles()
                .create(role);
    }

    @Override
    public boolean existRole(String roleName) {
        try {
            keycloak.realm(properties.getRealm())
                    .roles()
                    .get(roleName)
                    .toRepresentation();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public void asignRole(String userId, String roleName) {
        if (existRole(roleName)) {
            RoleRepresentation role = keycloak.realm(properties.getRealm())
                    .roles()
                    .get(roleName)
                    .toRepresentation();

            keycloak.realm(properties.getRealm())
                    .users()
                    .get(userId)
                    .roles()
                    .realmLevel()
                    .add(List.of(role));
        }
    }

    @Override
    public String createUserByKeyCloak(UserRequest userRequest) {
        UserRepresentation user = new UserRepresentation();
        user.setEnabled(true);
        user.setUsername(userRequest.getUsername());
        user.setEmail(userRequest.getEmail());
        user.setEmailVerified(true);
        user.setRequiredActions(Collections.emptyList());

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(userRequest.getPassword());
        credential.setTemporary(false);
        user.setCredentials(List.of(credential));

        Response response = keycloak.realm(properties.getRealm()).users().create(user);

        if (response.getStatus() == 201) {
            String userId = CreatedResponseUtil.getCreatedId(response);
            
            // Map permissions to Keycloak roles
            if (userRequest.getPermissions() != null) {
                userRequest.getPermissions().forEach(permission -> {
                    asignRole(userId, permission);
                });
            } else {
                asignRole(userId, "USER");
            }
            
            return userId;
        }

        if (response.getStatus() == 409) {
            throw new RuntimeException("User already exists in Keycloak");
        }

        throw new RuntimeException("Failed to create user in Keycloak: " + response.getStatusInfo().getReasonPhrase());
    }

    @Override
    public void deleteUser(String userId) {
        try {
            keycloak.realm(properties.getRealm())
                    .users()
                    .get(userId)
                    .remove();
        } catch (Exception e) {
            log.error("Failed to delete user from Keycloak: {}", e.getMessage());
            throw new RuntimeException("Could not delete user from Keycloak");
        }
    }
}