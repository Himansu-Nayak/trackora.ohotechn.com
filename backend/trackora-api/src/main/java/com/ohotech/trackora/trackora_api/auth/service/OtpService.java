package com.ohotech.trackora.trackora_api.auth.service;

import com.ohotech.trackora.trackora_api.auth.entity.EmailOtpToken;
import com.ohotech.trackora.trackora_api.auth.repository.EmailOtpTokenRepository;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.UUID;

@Service
public class OtpService {

    public static final String PURPOSE_REGISTRATION_VERIFY = "REGISTRATION_VERIFY";
    public static final String PURPOSE_PASSWORD_RESET = "PASSWORD_RESET";

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int MAX_ATTEMPTS = 5;
    private static final long RESEND_COOLDOWN_SECONDS = 60;

    private final EmailOtpTokenRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailDeliveryService emailDeliveryService;
    private final boolean exposeDevOtp;

    public OtpService(
            EmailOtpTokenRepository otpRepository,
            PasswordEncoder passwordEncoder,
            EmailDeliveryService emailDeliveryService,
            @Value("${trackora.security.expose-dev-otp:true}") boolean exposeDevOtp
    ) {
        this.otpRepository = otpRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailDeliveryService = emailDeliveryService;
        this.exposeDevOtp = exposeDevOtp;
    }

    @Transactional
    public String issueOtp(UUID userId, String email, String purpose, String subject, String contextLabel) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        otpRepository
                .findFirstByEmailIgnoreCaseAndPurposeAndConsumedAtIsNullOrderByCreatedAtDesc(
                        normalizedEmail,
                        purpose
                )
                .ifPresent(existing -> {
                    Instant earliestResend = existing.getCreatedAt().plusSeconds(RESEND_COOLDOWN_SECONDS);
                    if (Instant.now().isBefore(earliestResend)) {
                        throw new IllegalArgumentException(
                                "Please wait 60 seconds before requesting another verification code."
                        );
                    }
                });

        String otp = String.format("%06d", RANDOM.nextInt(1_000_000));
        String otpHash = passwordEncoder.encode(otp);
        Instant expiresAt = Instant.now().plus(15, ChronoUnit.MINUTES);

        otpRepository.save(new EmailOtpToken(userId, normalizedEmail, purpose, otpHash, expiresAt));
        boolean sentViaSmtp = emailDeliveryService.sendOtpEmail(normalizedEmail, subject, otp, contextLabel);

        if (!sentViaSmtp && exposeDevOtp) {
            return otp;
        }
        return null;
    }

    @Transactional
    public EmailOtpToken verifyAndConsume(String email, String purpose, String rawOtp) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        EmailOtpToken token = otpRepository
                .findFirstByEmailIgnoreCaseAndPurposeAndConsumedAtIsNullOrderByCreatedAtDesc(
                        normalizedEmail,
                        purpose
                )
                .orElseThrow(() -> new UnauthorizedException("No active verification code found. Request a new OTP."));

        if (Instant.now().isAfter(token.getExpiresAt())) {
            throw new UnauthorizedException("Verification code has expired. Request a new OTP.");
        }

        if (token.getAttempts() >= MAX_ATTEMPTS) {
            throw new UnauthorizedException("Too many invalid OTP attempts. Request a new verification code.");
        }

        if (!passwordEncoder.matches(rawOtp.trim(), token.getOtpHash())) {
            token.incrementAttempts();
            otpRepository.save(token);
            throw new UnauthorizedException("Invalid verification code.");
        }

        Instant now = Instant.now();
        int updated = otpRepository.consumeIfUnconsumed(token.getId(), now);
        if (updated == 0) {
            throw new UnauthorizedException("Verification code has already been used.");
        }
        token.setConsumedAt(now);
        return token;
    }
}
