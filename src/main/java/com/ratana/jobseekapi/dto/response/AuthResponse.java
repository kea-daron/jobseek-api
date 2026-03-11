package com.ratana.jobseekapi.dto.response;


import com.ratana.jobseekapi.enums.Role;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        Long userId,
        String email,
        String fullName,
        Role role
) {
    public AuthResponse(String accessToken, String refreshToken, Long userId, String email, String fullName, Role role) {
        this(accessToken, refreshToken, "Bearer", userId, email, fullName, role);
    }
}
