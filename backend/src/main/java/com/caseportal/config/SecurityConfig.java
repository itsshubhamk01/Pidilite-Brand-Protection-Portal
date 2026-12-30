package com.caseportal.config;

import com.caseportal.security.JwtAuthFilter;
import com.caseportal.repository.UserRepository;
import com.caseportal.security.AuthenticatedUser;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtDecoders;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableMethodSecurity // enables @PreAuthorize("hasRole('...')") on service/controller methods
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final UserRepository userRepository;
    @Value("${app.entra.enabled:false}") private boolean entraEnabled;
    @Value("${app.recruiter-access:false}") private boolean recruiterAccess;
    @Value("${app.entra.issuer-uri:}") private String entraIssuer;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> {
                if (recruiterAccess) {
                    auth.requestMatchers("/api/workspace/password", "/api/intake/v1/**", "/api/cases/external").denyAll();
                    auth.requestMatchers(org.springframework.http.HttpMethod.POST, "/api/admin/**").denyAll();
                    auth.requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/admin/**").denyAll();
                    auth.requestMatchers(org.springframework.http.HttpMethod.PATCH, "/api/admin/**").denyAll();
                    auth.requestMatchers(org.springframework.http.HttpMethod.DELETE, "/api/admin/**").denyAll();
                    auth.requestMatchers("/api/admin/database/**").denyAll();
                }
                auth.dispatcherTypeMatchers(jakarta.servlet.DispatcherType.ASYNC,jakarta.servlet.DispatcherType.ERROR).permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/", "/index.html", "/assets/**", "/favicon.svg", "/icons.svg", "/pidilite-logo.png", "/pidilite-mark.svg", "/login", "/dashboard", "/profile", "/cases", "/cases/**", "/notifications", "/reports", "/assistant", "/admin/**").permitAll()
                .requestMatchers("/api/auth/**", "/api/intake/v1/**", "/swagger-ui/**", "/v3/api-docs/**", "/actuator/health").permitAll()
                .anyRequest().authenticated();
            })
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        if (entraEnabled && entraIssuer != null && !entraIssuer.isBlank()) {
            http.oauth2ResourceServer(o -> o.jwt(j -> {
                j.decoder(JwtDecoders.fromIssuerLocation(entraIssuer));
                j.jwtAuthenticationConverter(jwt -> {
                    String email = jwt.getClaimAsString("preferred_username");
                    if (email == null) email = jwt.getClaimAsString("email");
                    final String identity = email;
                    UserRepository ur = userRepository;
                    var u = ur.findByEmail(identity).filter(x->x.isActive()).orElseThrow(() -> new org.springframework.security.core.AuthenticationException("Entra user is not provisioned"){});
                    var converter = new JwtAuthenticationConverter();
                    var token = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        new AuthenticatedUser(u.getId(),u.getEmail(),u.getRole().name()), null,
                        java.util.List.of(new SimpleGrantedAuthority("ROLE_"+u.getRole().name())));
                    return token;
                });
            }));
        }

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        String configuredOrigins = System.getenv().getOrDefault("ALLOWED_ORIGINS", "http://localhost:5173");
        config.setAllowedOrigins(Arrays.stream(configuredOrigins.split(","))
                .map(String::trim).filter(s -> !s.isBlank()).toList());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
