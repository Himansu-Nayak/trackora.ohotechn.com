package com.ohotech.trackora.trackora_api.auth.service;

import com.ohotech.trackora.trackora_api.audit.service.AuditLogService;
import com.ohotech.trackora.trackora_api.auth.dto.LoginRequest;
import com.ohotech.trackora.trackora_api.auth.dto.LoginResponse;
import com.ohotech.trackora.trackora_api.auth.entity.UserSession;
import com.ohotech.trackora.trackora_api.auth.repository.LoginHistoryRepository;
import com.ohotech.trackora.trackora_api.auth.repository.UserSessionRepository;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.identity.entity.User;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.identity.entity.UserStatus;
import com.ohotech.trackora.trackora_api.identity.repository.UserRepository;
import com.ohotech.trackora.trackora_api.organisation.entity.Organisation;
import com.ohotech.trackora.trackora_api.security.JwtTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.json.JsonMapper;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private JwtTokenService jwtTokenService;
    private OtpService otpService;
    private UserSessionRepository sessionRepository;
    private LoginHistoryRepository loginHistoryRepository;
    private AuditLogService auditLogService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = new BCryptPasswordEncoder(4);
        jwtTokenService = new JwtTokenService(
                "trackora-test-jwt-secret-key-at-least-32-bytes-long",
                3600,
                JsonMapper.builder().build()
        );
        otpService = mock(OtpService.class);
        sessionRepository = mock(UserSessionRepository.class);
        loginHistoryRepository = mock(LoginHistoryRepository.class);
        auditLogService = mock(AuditLogService.class);
        when(sessionRepository.save(any(UserSession.class))).thenAnswer(inv -> inv.getArgument(0));
        authService = new AuthService(
                userRepository,
                passwordEncoder,
                jwtTokenService,
                otpService,
                sessionRepository,
                loginHistoryRepository,
                auditLogService,
                3600
        );
    }

    @Test
    void shouldAuthenticateActiveUserAndReturnToken() {
        Organisation org = new Organisation("OHOTECH", "ohotech");
        ReflectionTestUtils.setField(org, "id", UUID.randomUUID());
        User user = new User(
                org,
                "admin@ohotechn.com",
                passwordEncoder.encode("StrongPassword@123"),
                "Himansu Nayak",
                UserRole.ORG_ADMIN
        );
        ReflectionTestUtils.setField(user, "id", UUID.randomUUID());

        when(userRepository.findByEmailIgnoreCase("admin@ohotechn.com"))
                .thenReturn(Optional.of(user));

        LoginResponse response = authService.login(
                new LoginRequest("admin@ohotechn.com", "StrongPassword@123"),
                "127.0.0.1",
                "JUnit"
        );

        assertNotNull(response.token());
        assertEquals("admin@ohotechn.com", response.user().email());
        assertEquals("OHOTECH", response.user().organisationName());
        assertEquals("ORG_ADMIN", response.user().role());
    }

    @Test
    void shouldRejectInvalidPassword() {
        Organisation org = new Organisation("OHOTECH", "ohotech");
        ReflectionTestUtils.setField(org, "id", UUID.randomUUID());
        User user = new User(
                org,
                "admin@ohotechn.com",
                passwordEncoder.encode("StrongPassword@123"),
                "Himansu Nayak",
                UserRole.ORG_ADMIN
        );
        ReflectionTestUtils.setField(user, "id", UUID.randomUUID());

        when(userRepository.findByEmailIgnoreCase("admin@ohotechn.com"))
                .thenReturn(Optional.of(user));

        assertThrows(
                UnauthorizedException.class,
                () -> authService.login(new LoginRequest("admin@ohotechn.com", "WrongPassword"), "127.0.0.1", "JUnit")
        );
    }

    @Test
    void shouldRejectPendingApprovalUser() {
        Organisation org = new Organisation("OHOTECH", "ohotech");
        User user = new User(
                org,
                "admin@ohotechn.com",
                passwordEncoder.encode("StrongPassword@123"),
                "Himansu Nayak",
                UserRole.ORG_ADMIN
        );
        user.setStatus(UserStatus.PENDING_APPROVAL);

        when(userRepository.findByEmailIgnoreCase("admin@ohotechn.com"))
                .thenReturn(Optional.of(user));

        UnauthorizedException ex = assertThrows(
                UnauthorizedException.class,
                () -> authService.login(new LoginRequest("admin@ohotechn.com", "StrongPassword@123"), "127.0.0.1", "JUnit")
        );
        assertTrue(ex.getMessage().contains("pending Admin approval"));
    }
}
