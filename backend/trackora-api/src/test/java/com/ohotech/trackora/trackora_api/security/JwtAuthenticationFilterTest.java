package com.ohotech.trackora.trackora_api.security;

import com.ohotech.trackora.trackora_api.auth.entity.UserSession;
import com.ohotech.trackora.trackora_api.auth.repository.UserSessionRepository;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {

    private final JwtTokenService tokenService = new JwtTokenService(
            "trackora-test-jwt-secret-key-at-least-32-bytes-long",
            3600,
            JsonMapper.builder().build()
    );

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldAuthenticateActiveSessionAndRejectRevokedSession() throws Exception {
        UUID sessionId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID orgId = UUID.randomUUID();

        UserSession session = new UserSession(
                sessionId,
                userId,
                orgId,
                "127.0.0.1",
                "JUnit",
                Instant.now().plusSeconds(3600)
        );

        UserSessionRepository repo = mock(UserSessionRepository.class);
        when(repo.findById(sessionId)).thenReturn(Optional.of(session));

        ObjectProvider<UserSessionRepository> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(repo);

        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(tokenService, provider);

        String token = tokenService.generateToken(
                new TrackoraPrincipal(userId, orgId, "admin@acme.com", "Admin", UserRole.ORG_ADMIN, sessionId)
        );

        MockHttpServletRequest req1 = new MockHttpServletRequest();
        req1.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        filter.doFilterInternal(req1, new MockHttpServletResponse(), mock(FilterChain.class));
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());

        // Now revoke session server-side (simulating logout) and reuse the exact same JWT
        SecurityContextHolder.clearContext();
        session.revoke();

        MockHttpServletRequest req2 = new MockHttpServletRequest();
        req2.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        filter.doFilterInternal(req2, new MockHttpServletResponse(), mock(FilterChain.class));
        assertNull(SecurityContextHolder.getContext().getAuthentication(),
                "Revoked session JWT must be rejected immediately.");
    }
}
