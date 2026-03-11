package com.ratana.jobseekapi.service;


import com.ratana.jobseekapi.dto.request.LoginRequest;
import com.ratana.jobseekapi.dto.request.RefreshTokenRequest;
import com.ratana.jobseekapi.dto.request.RegisterRequest;
import com.ratana.jobseekapi.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(RefreshTokenRequest request);

    void logout(String token);
}
