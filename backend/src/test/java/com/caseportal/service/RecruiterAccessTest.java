package com.caseportal.service;

import com.caseportal.entity.User;
import com.caseportal.entity.enums.Role;
import com.caseportal.repository.UserRepository;
import com.caseportal.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RecruiterAccessTest {
    private final UserRepository users = mock(UserRepository.class);
    private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
    private final JwtService jwt = mock(JwtService.class);
    private final AuthService auth = new AuthService(users, mock(PasswordEncoder.class), jwt, jdbc);

    @Test void disabledOnPrimaryPortal() {
        ReflectionTestUtils.setField(auth, "production", true);
        ReflectionTestUtils.setField(auth, "recruiterAccess", true);
        ReflectionTestUtils.setField(auth, "demoData", true);
        assertFalse(auth.recruiterEnabled());
        assertThrows(ResponseStatusException.class, () -> auth.recruiterLogin("SUPER_ADMIN"));
        verifyNoInteractions(users, jdbc, jwt);
    }

    @Test void requiresDedicatedDatabase() {
        ReflectionTestUtils.setField(auth, "recruiterAccess", true);
        ReflectionTestUtils.setField(auth, "demoData", true);
        when(jdbc.queryForObject("select current_database()",String.class)).thenReturn("neondb");
        assertFalse(auth.recruiterEnabled());
        assertThrows(ResponseStatusException.class, () -> auth.recruiterLogin("VIEWER"));
        verifyNoInteractions(users, jwt);
    }

    @Test void issuesRealSessionForProvisionedRole() {
        ReflectionTestUtils.setField(auth, "recruiterAccess", true);
        ReflectionTestUtils.setField(auth, "demoData", true);
        when(jdbc.queryForObject("select current_database()",String.class)).thenReturn("bpp_recruiter_demo");
        User viewer=User.builder().id(5L).email("viewer@example.com").fullName("Viewer").active(true).role(Role.VIEWER).build();
        when(users.findByEmail(viewer.getEmail())).thenReturn(Optional.of(viewer));
        when(jwt.generateToken(viewer.getEmail(),"VIEWER",5L)).thenReturn("demo-token");
        assertTrue(auth.recruiterEnabled());
        var result=auth.recruiterLogin("VIEWER");
        assertEquals("VIEWER",result.role());
        assertEquals("demo-token",result.token());
        verify(users).save(viewer);
    }
}
