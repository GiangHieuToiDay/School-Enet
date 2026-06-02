package com.education.fschool.service;

import com.education.fschool.dto.request.UserRequest;
import com.education.fschool.entity.User;

public interface KeyCloakService {

    public void createRole(String roleName);
    public boolean existRole(String roleName);
    public void asignRole(String UserId, String roleName);
    public String createUserByKeyCloak(UserRequest userRequest);
    public void deleteUser(String userId);

}
