package com.ohotech.trackora.trackora_api.auth.service;

import com.ohotech.trackora.trackora_api.audit.service.AuditLogService;
import com.ohotech.trackora.trackora_api.auth.dto.AuthUserResponse;
import com.ohotech.trackora.trackora_api.auth.dto.LoginRequest;
import com.ohotech.trackora.trackora_api.auth.dto.LoginResponse;
import com.ohotech.trackora.trackora_api.auth.entity.LoginHistory;
import com.ohotech.trackora.trackora_api.auth.entity.UserSession;
import com.ohotech.trackora.trackora_api.auth.repository.LoginHistoryRepository;
import com.ohotech.trackora.trackora_api.auth.repository.UserSessionRepository;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.identity.entity.User;
import com.ohotech.trackora.trackora_api.identity.entity.UserStatus;
import com.ohotech.trackora.trackora_api.identity.repository.UserRepository;
import com.ohotech.trackora.trackora_api.organisation.entity.Organisation;
import com.ohotech.trackora.trackora_api.organisation.entity.OrganisationStatus;
import com.ohotech.trackora.trackora_api.security.JwtTokenService;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final OtpService otpService;
    private final UserSessionRepository sessionRepository;
    private final LoginHistoryRepository loginHistoryRepository;
    private final AuditLogService auditLogService;
    private final long expirationSeconds;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenService jwtTokenService,
            OtpService otpService,
            UserSessionRepository sessionRepository,
            LoginHistoryRepository loginHistoryRepository,
            AuditLogService auditLogService,
            @Value("${trackora.security.jwt-expiration-seconds:86400}") long expirationSeconds
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.otpService = otpService;
        this.sessionRepository = sessionRepository;
        this.loginHistoryRepository = loginHistoryRepository;
        this.auditLogService = auditLogService;
        this.expirationSeconds = expirationSeconds;
    }

    @Transactional
    public LoginResponse login(LoginRequest request, String ipAddress, String userAgent) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail).orElse(null);

        if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            recordLoginAttempt(user != null ? user.getId() : null, normalizedEmail, false, ipAddress, userAgent, "Invalid credentials");
            throw new UnauthorizedException("Invalid work email or password.");
        }

        if (user.getStatus() == UserStatus.PENDING_VERIFICATION) {
            recordLoginAttempt(user.getId(), normalizedEmail, false, ipAddress, userAgent, "Email not verified");
            throw new UnauthorizedException("Please verify your email OTP before signing in.");
        }
        if (user.getStatus() == UserStatus.PENDING_APPROVAL) {
            recordLoginAttempt(user.getId(), normalizedEmail, false, ipAddress, userAgent, "Pending Admin approval");
            throw new UnauthorizedException("Your email is verified, and your workspace is pending Admin approval.");
        }
        if (user.getStatus() != UserStatus.ACTIVE) {
            recordLoginAttempt(user.getId(), normalizedEmail, false, ipAddress, userAgent, "Account inactive: " + user.getStatus());
            throw new UnauthorizedException("This account is not active. Contact your administrator.");
        }

        Organisation org = user.getOrganisation();
        if (org != null && org.getStatus() == OrganisationStatus.PENDING_APPROVAL) {
            recordLoginAttempt(user.getId(), normalizedEmail, false, ipAddress, userAgent, "Org pending approval");
            throw new UnauthorizedException("Your organisation workspace is pending Admin approval.");
        }
        if (org != null && org.getStatus() != OrganisationStatus.ACTIVE) {
            recordLoginAttempt(user.getId(), normalizedEmail, false, ipAddress, userAgent, "Org inactive: " + org.getStatus());
            throw new UnauthorizedException("Your organisation workspace is not active.");
        }

        UUID sessionId = UUID.randomUUID();
        UUID orgId = org != null ? org.getId() : null;
        sessionRepository.save(
                new UserSession(
                        sessionId,
                        user.getId(),
                        orgId,
                        ipAddress,
                        truncate(userAgent, 290),
                        Instant.now().plusSeconds(expirationSeconds)
                )
        );
        recordLoginAttempt(user.getId(), normalizedEmail, true, ipAddress, userAgent, null);
        auditLogService.record(orgId, user.getId(), user.getEmail(), "USER_LOGIN", "USER", user.getId().toString(), "Authenticated session created");

        TrackoraPrincipal principal = new TrackoraPrincipal(
                user.getId(),
                orgId,
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                sessionId
        );

        String token = jwtTokenService.generateToken(principal);
        AuthUserResponse userResponse = new AuthUserResponse(
                user.getId(),
                orgId,
                org != null ? org.getName() : "Platform",
                org != null ? org.getSlug() : "platform",
                user.getEmail(),
                user.getFullName(),
                user.getRole().name()
        );

        return new LoginResponse(token, userResponse);
    }

    @Transactional
    public void logout(TrackoraPrincipal principal) {
        if (principal == null) {
            return;
        }
        if (principal.sessionId() != null) {
            sessionRepository.findById(principal.sessionId()).ifPresent(session -> {
                session.revoke();
                sessionRepository.save(session);
            });
        }
        auditLogService.record(
                principal.organisationId(),
                principal.userId(),
                principal.email(),
                "USER_LOGOUT",
                "USER_SESSION",
                principal.sessionId() != null ? principal.sessionId().toString() : null,
                "Session revoked on logout"
        );
    }

    @Transactional(readOnly = true)
    public AuthUserResponse getCurrentUser(TrackoraPrincipal principal) {
        User user = userRepository.findById(principal.userId())
                .orElseThrow(() -> new UnauthorizedException("Session user no longer exists."));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new UnauthorizedException("This account is not active.");
        }
        Organisation org = user.getOrganisation();

        return new AuthUserResponse(
                user.getId(),
                org != null ? org.getId() : null,
                org != null ? org.getName() : "Platform",
                org != null ? org.getSlug() : "platform",
                user.getEmail(),
                user.getFullName(),
                user.getRole().name()
        );
    }

    @Transactional
    public String requestPasswordReset(String email) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        return userRepository.findByEmailIgnoreCase(normalizedEmail)
                .map(user -> otpService.issueOtp(
                        user.getId(),
                        user.getEmail(),
                        OtpService.PURPOSE_PASSWORD_RESET,
                        "TRACKORA — Password Reset Verification Code",
                        "password reset"
                ))
                .orElse(null);
    }

    @Transactional
    public void resetPassword(String email, String otp, String newPassword) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        otpService.verifyAndConsume(normalizedEmail, OtpService.PURPOSE_PASSWORD_RESET, otp);

        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new UnauthorizedException("Account not found."));

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        revokeAllUserSessions(user.getId());
        auditLogService.record(
                user.getOrganisation() != null ? user.getOrganisation().getId() : null,
                user.getId(),
                user.getEmail(),
                "PASSWORD_RESET",
                "USER",
                user.getId().toString(),
                "Password reset via email OTP; prior sessions revoked"
        );
    }

    @Transactional
    public void changePassword(TrackoraPrincipal principal, String currentPassword, String newPassword) {
        if (principal == null) {
            throw new UnauthorizedException("Authentication is required.");
        }
        User user = userRepository.findById(principal.userId())
                .orElseThrow(() -> new UnauthorizedException("Account not found."));

        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new UnauthorizedException("Current password is incorrect.");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        auditLogService.record(
                principal.organisationId(),
                user.getId(),
                user.getEmail(),
                "PASSWORD_CHANGED",
                "USER",
                user.getId().toString(),
                "Password updated by authenticated user"
        );
    }

    private void revokeAllUserSessions(UUID userId) {
        for (UserSession session : sessionRepository.findAllByUserIdOrderByCreatedAtDesc(userId)) {
            if (session.getRevokedAt() == null) {
                session.revoke();
                sessionRepository.save(session);
            }
        }
    }

    private void recordLoginAttempt(
            UUID userId,
            String email,
            boolean success,
            String ipAddress,
            String userAgent,
            String failureReason
    ) {
        long recentFailures = loginHistoryRepository.countByEmailIgnoreCaseAndSuccessFalseAndCreatedAtAfter(
                email,
                Instant.now().minus(15, ChronoUnit.MINUTES)
        );
        boolean suspicious = recentFailures >= 3;
        loginHistoryRepository.save(
                new LoginHistory(
                        userId,
                        email,
                        success,
                        truncate(ipAddress, 60),
                        truncate(userAgent, 290),
                        suspicious,
                        failureReason
                )
        );
    }

    private String truncate(String value, int max) {
        if (value == null) {
            return null;
        }
        return value.length() > max ? value.substring(0, max) : value;
    }
}
