package com.ratana.jobseekapi.service;


import com.ratana.jobseekapi.dto.response.UserResponse;
import com.ratana.jobseekapi.enums.Role;

import java.util.List;

public interface UserService {

    UserResponse getCurrentUser(String email);

    List<UserResponse> getAllUsers();

    List<UserResponse> getUsersByRole(Role role);

    UserResponse getUserById(Long id);
}
