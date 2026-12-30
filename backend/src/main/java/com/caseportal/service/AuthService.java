package com.caseportal.service;

import com.caseportal.dto.AuthDtos.LoginRequest;
import com.caseportal.dto.AuthDtos.LoginResponse;
import com.caseportal.entity.User;
import com.caseportal.exception.ResourceNotFoundException;
import com.caseportal.repository.UserRepository;
import com.caseportal.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

/**
 * Local username/password login for dev & demo purposes. In production
 * this is replaced by validating an OAuth2/OIDC id_token issued by
 * Microsoft Entra ID (the SSO box in the SRS architecture diagram) -
 * everything downstream (JwtService, RBAC) stays the same either way,
 * because we still mint our own short-lived app JWT after SSO succeeds.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    @org.springframework.beans.factory.annotation.Value("${app.production:false}") private boolean production;

    public LoginResponse login(LoginRequest request) {
        if(production && request.email().endsWith("@example.com")) throw new BadCredentialsException("Invalid credentials");
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!user.isActive()) {
            throw new BadCredentialsException("Account is deactivated");
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        user.setLastLoginDate(LocalDateTime.now());
        userRepository.save(user);
        String token = jwtService.generateToken(user.getEmail(), user.getRole().name(), user.getId());
        return new LoginResponse(token, user.getFullName(), user.getRole().name(), user.getId());
    }
}
