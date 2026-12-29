package com.ohotech.trackora.trackora_api.security;

import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenServiceTest {

    private final JwtTokenService tokenService = new JwtTokenService(
            "trackora-test-jwt-secret-key-at-least-32-bytes-long",
            3600,
            JsonMapper.builder().build()
    );

    @Test
    void shouldGenerateAndValidateJwtToken() {
        TrackoraPrincipal principal = new TrackoraPrincipal(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "admin@ohotechn.com",
                "Himansu Nayak",
                UserRole.ORG_ADMIN
        );

        String token = tokenService.generateToken(principal);
        Optional<TrackoraPrincipal> parsed = tokenService.parseAndValidate(token);

        assertTrue(parsed.isPresent());
        assertEquals(principal.userId(), parsed.get().userId());
        assertEquals(principal.organisationId(), parsed.get().organisationId());
        assertEquals("admin@ohotechn.com", parsed.get().email());
        assertEquals(UserRole.ORG_ADMIN, parsed.get().role());
    }

    @Test
    void shouldRejectTamperedToken() {
        TrackoraPrincipal principal = new TrackoraPrincipal(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "admin@ohotechn.com",
                "Himansu Nayak",
                UserRole.ORG_ADMIN
        );

        String token = tokenService.generateToken(principal);
        String tampered = token.substring(0, token.length() - 2) + "xx";

        assertTrue(tokenService.parseAndValidate(tampered).isEmpty());
    }
}
