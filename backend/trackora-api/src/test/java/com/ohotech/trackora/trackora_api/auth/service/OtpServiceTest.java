package com.ohotech.trackora.trackora_api.auth.service;

import com.ohotech.trackora.trackora_api.auth.entity.EmailOtpToken;
import com.ohotech.trackora.trackora_api.auth.repository.EmailOtpTokenRepository;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OtpServiceTest {

    private final EmailOtpTokenRepository otpRepository = mock(EmailOtpTokenRepository.class);
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final EmailDeliveryService emailDeliveryService = mock(EmailDeliveryService.class);
    private final OtpService otpService = new OtpService(otpRepository, passwordEncoder, emailDeliveryService, false);

    @Test
    void shouldConsumeValidOtpOnceAndRejectConcurrentReuse() {
        String rawOtp = "482910";
        EmailOtpToken token = new EmailOtpToken(
                UUID.randomUUID(),
                "user@acme.com",
                OtpService.PURPOSE_PASSWORD_RESET,
                passwordEncoder.encode(rawOtp),
                Instant.now().plus(10, ChronoUnit.MINUTES)
        );
        when(otpRepository.findFirstByEmailIgnoreCaseAndPurposeAndConsumedAtIsNullOrderByCreatedAtDesc(
                "user@acme.com", OtpService.PURPOSE_PASSWORD_RESET))
                .thenReturn(Optional.of(token));
        when(otpRepository.consumeIfUnconsumed(eq(token.getId()), any())).thenReturn(1).thenReturn(0);

        EmailOtpToken consumed = otpService.verifyAndConsume("user@acme.com", OtpService.PURPOSE_PASSWORD_RESET, rawOtp);
        assertNotNull(consumed.getConsumedAt());

        assertThrows(
                UnauthorizedException.class,
                () -> otpService.verifyAndConsume("user@acme.com", OtpService.PURPOSE_PASSWORD_RESET, rawOtp)
        );
    }

    @Test
    void shouldRejectExpiredOtp() {
        String rawOtp = "123456";
        EmailOtpToken expired = new EmailOtpToken(
                UUID.randomUUID(),
                "user@acme.com",
                OtpService.PURPOSE_REGISTRATION_VERIFY,
                passwordEncoder.encode(rawOtp),
                Instant.now().minus(1, ChronoUnit.MINUTES)
        );
        when(otpRepository.findFirstByEmailIgnoreCaseAndPurposeAndConsumedAtIsNullOrderByCreatedAtDesc(
                "user@acme.com", OtpService.PURPOSE_REGISTRATION_VERIFY))
                .thenReturn(Optional.of(expired));

        assertThrows(
                UnauthorizedException.class,
                () -> otpService.verifyAndConsume("user@acme.com", OtpService.PURPOSE_REGISTRATION_VERIFY, rawOtp)
        );
    }
}
