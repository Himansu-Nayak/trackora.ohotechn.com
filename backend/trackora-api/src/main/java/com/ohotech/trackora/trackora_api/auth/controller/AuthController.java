package com.ohotech.trackora.trackora_api.auth.controller;

import com.ohotech.trackora.trackora_api.auth.dto.AuthUserResponse;
import com.ohotech.trackora.trackora_api.auth.dto.LoginRequest;
import com.ohotech.trackora.trackora_api.auth.dto.LoginResponse;
import com.ohotech.trackora.trackora_api.auth.service.AuthService;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.security.JwtAuthenticationFilter;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final long expirationSeconds;
    private final boolean cookieSecure;

    public AuthController(
            AuthService authService,
            @Value("${trackora.security.jwt-expiration-seconds:86400}") long expirationSeconds,
            @Value("${trackora.security.cookie-secure:false}") boolean cookieSecure
    ) {
        this.authService = authService;
        this.expirationSeconds = expirationSeconds;
        this.cookieSecure = cookieSecure;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        LoginResponse response = authService.login(
                request,
                httpRequest.getRemoteAddr(),
                httpRequest.getHeader(HttpHeaders.USER_AGENT)
        );

        ResponseCookie cookie = ResponseCookie.from(JwtAuthenticationFilter.AUTH_COOKIE_NAME, response.token())
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(expirationSeconds)
                .sameSite("Lax")
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(
            @AuthenticationPrincipal TrackoraPrincipal principal
    ) {
        authService.logout(principal);

        ResponseCookie cookie = ResponseCookie.from(JwtAuthenticationFilter.AUTH_COOKIE_NAME, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(0)
                .sameSite("Lax")
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(Map.of("message", "Signed out and session revoked."));
    }

    @GetMapping("/me")
    public ResponseEntity<AuthUserResponse> me(@AuthenticationPrincipal TrackoraPrincipal principal) {
        if (principal == null) {
            throw new UnauthorizedException("Authentication is required.");
        }
        return ResponseEntity.ok(authService.getCurrentUser(principal));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ForgotPasswordResponse> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request
    ) {
        String devOtp = authService.requestPasswordReset(request.email());
        return ResponseEntity.ok(
                new ForgotPasswordResponse(
                        "If an account exists for this email, a 6-digit reset OTP has been sent.",
                        devOtp
                )
        );
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        authService.resetPassword(request.email(), request.otp(), request.newPassword());
        return ResponseEntity.ok(
                Map.of("message", "Password updated successfully. You may now sign in.")
        );
    }

    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        authService.changePassword(principal, request.currentPassword(), request.newPassword());
        return ResponseEntity.ok(Map.of("message", "Password changed successfully."));
    }

    public record ForgotPasswordRequest(
            @NotBlank(message = "Work email is required.") @Email String email
    ) {
    }

    public record ForgotPasswordResponse(String message, String devOtpPreview) {
    }

    public record ResetPasswordRequest(
            @NotBlank(message = "Work email is required.") @Email String email,
            @NotBlank(message = "OTP is required.")
            @Pattern(regexp = "^\\d{6}$", message = "OTP must be a 6-digit code.")
            String otp,
            @NotBlank(message = "New password is required.")
            @Size(min = 12, max = 128, message = "Password must be between 12 and 128 characters.")
            String newPassword
    ) {
    }

    public record ChangePasswordRequest(
            @NotBlank(message = "Current password is required.") String currentPassword,
            @NotBlank(message = "New password is required.")
            @Size(min = 12, max = 128, message = "Password must be between 12 and 128 characters.")
            String newPassword
    ) {
    }
}
