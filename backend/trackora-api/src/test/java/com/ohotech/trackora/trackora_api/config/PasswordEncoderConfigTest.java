package com.ohotech.trackora.trackora_api.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class PasswordEncoderConfigTest {

    private final PasswordEncoder passwordEncoder =
            new PasswordEncoderConfig().passwordEncoder();

    @Test
    void encodesPasswordIntoNonPlainTextHash() {
        String password = "StrongPassword123!";
        String hash = passwordEncoder.encode(password);

        assertNotNull(hash);
        assertNotEquals(password, hash);
    }

    @Test
    void verifiesCorrectPassword() {
        String password = "StrongPassword123!";
        String hash = passwordEncoder.encode(password);

        assertTrue(passwordEncoder.matches(password, hash));
    }

    @Test
    void rejectsIncorrectPassword() {
        String password = "StrongPassword123!";
        String hash = passwordEncoder.encode(password);

        assertFalse(
                passwordEncoder.matches("WrongPassword123!", hash)
        );
    }

    @Test
    void generatesDifferentHashesForSamePassword() {
        String password = "StrongPassword123!";

        String firstHash = passwordEncoder.encode(password);
        String secondHash = passwordEncoder.encode(password);

        assertNotEquals(firstHash, secondHash);
        assertTrue(passwordEncoder.matches(password, firstHash));
        assertTrue(passwordEncoder.matches(password, secondHash));
    }
}