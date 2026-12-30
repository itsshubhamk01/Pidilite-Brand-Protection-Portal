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
    private final org.springframework.jdbc.core.JdbcTemplate jdbc;
    @org.springframework.beans.factory.annotation.Value("${app.recruiter-access:false}") private boolean recruiterAccess;
    @org.springframework.beans.factory.annotation.Value("${app.demo.enabled:true}") private boolean demoData;

    public boolean recruiterEnabled() {
        return recruiterAccess && !production && demoData && "bpp_recruiter_demo".equals(jdbc.queryForObject("select current_database()", String.class));
    }

    public LoginResponse recruiterLogin(String role) {
        if (!recruiterEnabled()) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
        String email = switch (role) {
            case "SUPER_ADMIN" -> "admin@example.com";
            case "COPYCAT_ADMIN" -> "copycat.admin@example.com";
            case "COUNTERFEIT_ADMIN" -> "counterfeit.admin@example.com";
            case "RND" -> "rnd@example.com";
            case "VIEWER" -> "viewer@example.com";
            default -> throw new IllegalArgumentException("Unknown recruiter role");
        };
        User user = userRepository.findByEmail(email).filter(u -> u.isActive() && u.getRole().name().equals(role)).orElseThrow(() -> new BadCredentialsException("Role is unavailable"));
        return issueSession(user);
    }
    @org.springframework.beans.factory.annotation.Value("${app.production:false}") private boolean production;

    public LoginResponse login(LoginRequest request) {
        if(recruiterAccess) throw new BadCredentialsException("Use recruiter access on this showcase");
        if(production && request.email().endsWith("@example.com")) throw new BadCredentialsException("Invalid credentials");
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!user.isActive()) {
            throw new BadCredentialsException("Account is deactivated");
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        return issueSession(user);
    }

    private LoginResponse issueSession(User user) {
        user.setLastLoginDate(LocalDateTime.now());
        userRepository.save(user);
        String token = jwtService.generateToken(user.getEmail(), user.getRole().name(), user.getId());
        return new LoginResponse(token, user.getFullName(), user.getRole().name(), user.getId());
    }
}
