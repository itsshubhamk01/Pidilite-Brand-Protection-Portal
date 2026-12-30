package com.caseportal.controller;

import com.caseportal.dto.AuthDtos.LoginRequest;
import com.caseportal.dto.AuthDtos.LoginResponse;
import com.caseportal.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@org.springframework.transaction.annotation.Transactional
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @GetMapping("/recruiter-access")
    public java.util.Map<String,Boolean> recruiterAccess(){ return java.util.Map.of("enabled", authService.recruiterEnabled()); }

    @PostMapping("/recruiter-access/{role}")
    public LoginResponse recruiter(@PathVariable String role){ return authService.recruiterLogin(role); }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
