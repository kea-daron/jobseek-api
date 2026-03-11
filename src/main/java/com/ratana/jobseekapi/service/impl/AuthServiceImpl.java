package com.ratana.jobseekapi.service.impl;

import com.ratana.jobseekapi.Exception.AuthException;
import com.ratana.jobseekapi.dto.request.LoginRequest;
import com.ratana.jobseekapi.dto.request.RefreshTokenRequest;
import com.ratana.jobseekapi.dto.request.RegisterRequest;
import com.ratana.jobseekapi.dto.response.AuthResponse;
import com.ratana.jobseekapi.model.AppUser;
import com.ratana.jobseekapi.model.Token;
import com.ratana.jobseekapi.repository.TokenRepository;
import com.ratana.jobseekapi.repository.UserRepository;
import com.ratana.jobseekapi.service.AuthService;
import com.ratana.jobseekapi.util.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new AuthException("Email already registered: " + request.email());
        }

        AppUser user = AppUser.builder()
                .fullName(request.fullName())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .phoneNumber(request.phoneNumber())
                .role(request.role())
                .enabled(true)
                .build();

        AppUser savedUser = userRepository.save(user);

        String accessToken = jwtService.generateToken(savedUser);
        String refreshToken = jwtService.generateRefreshToken(savedUser);

        saveUserToken(savedUser, accessToken);

        return new AuthResponse(
                accessToken, refreshToken,
                savedUser.getId(), savedUser.getEmail(),
                savedUser.getFullName(), savedUser.getRole()
        );
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password())
            );
        } catch (BadCredentialsException e) {
            throw new AuthException("Invalid email or password");
        }

        AppUser user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new AuthException("User not found"));

        String accessToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        revokeAllUserTokens(user);
        saveUserToken(user, accessToken);

        return new AuthResponse(
                accessToken, refreshToken,
                user.getId(), user.getEmail(),
                user.getFullName(), user.getRole()
        );
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.refreshToken();
        String userEmail = jwtService.extractUsername(refreshToken);

        if (userEmail == null) {
            throw new AuthException("Invalid refresh token");
        }

        AppUser user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new AuthException("User not found"));

        if (!jwtService.isTokenValid(refreshToken, user)) {
            throw new AuthException("Refresh token is expired or invalid");
        }

        String newAccessToken = jwtService.generateToken(user);
        String newRefreshToken = jwtService.generateRefreshToken(user);

        revokeAllUserTokens(user);
        saveUserToken(user, newAccessToken);

        return new AuthResponse(
                newAccessToken, newRefreshToken,
                user.getId(), user.getEmail(),
                user.getFullName(), user.getRole()
        );
    }

    @Override
    @Transactional
    public void logout(String tokenValue) {
        Token token = tokenRepository.findByToken(tokenValue)
                .orElseThrow(() -> new AuthException("Token not found"));
        token.setRevoked(true);
        token.setExpired(true);
        tokenRepository.save(token);
    }

    private void saveUserToken(AppUser user, String jwtToken) {
        Token token = Token.builder()
                .user(user)
                .token(jwtToken)
                .expired(false)
                .revoked(false)
                .expiresAt(LocalDateTime.now().plusDays(1))
                .build();
        tokenRepository.save(token);
    }

    private void revokeAllUserTokens(AppUser user) {
        List<Token> validTokens = tokenRepository.findAllValidTokensByUser(user.getId());
        if (validTokens.isEmpty()) return;
        validTokens.forEach(t -> {
            t.setRevoked(true);
            t.setExpired(true);
        });
        tokenRepository.saveAll(validTokens);
    }
}
