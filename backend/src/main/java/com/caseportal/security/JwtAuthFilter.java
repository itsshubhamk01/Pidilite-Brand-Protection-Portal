package com.caseportal.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Validates the bearer JWT on every request and populates the Spring
 * Security context with the caller's role, which downstream
 * @PreAuthorize checks (RBAC, FR-09 to FR-13) rely on.
 *
 * In production this filter is replaced/augmented by an OAuth2 resource
 * server config that validates tokens issued by Microsoft Entra ID (SSO),
 * but the RBAC model below is identical either way.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final com.caseportal.repository.UserRepository users;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                     @NonNull HttpServletResponse response,
                                     @NonNull FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(7);
        try {
            String email = jwtService.extractEmail(token);
            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                if (jwtService.isTokenValid(token, email)) {
                    String role = jwtService.extractRole(token);
                    Long userId = jwtService.extractUserId(token);

                    var user=users.findById(userId).filter(u->u.isActive()&&u.getEmail().equals(email)&&u.getRole().name().equals(role)).orElseThrow();
                    var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
                    var authToken = new UsernamePasswordAuthenticationToken(
                            new AuthenticatedUser(userId, email, role), null, authorities);
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception ex) {
            // Invalid/expired token - leave context unauthenticated,
            // Spring Security will reject with 401/403 downstream.
        }

        filterChain.doFilter(request, response);
    }
}
