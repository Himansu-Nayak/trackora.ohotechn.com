package com.ohotech.trackora.trackora_api.registration.controller;

import com.ohotech.trackora.trackora_api.registration.dto.RegisterOrganisationRequest;
import com.ohotech.trackora.trackora_api.registration.service.OrganisationRegistrationService;
import com.ohotech.trackora.trackora_api.registration.service.RegisteredOrganisationResult;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organisations")
public class OrganisationRegistrationController {

    private final OrganisationRegistrationService registrationService;

    public OrganisationRegistrationController(
            OrganisationRegistrationService registrationService
    ) {
        this.registrationService = registrationService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(
            @Valid @RequestBody RegisterOrganisationRequest request
    ) {
        RegisteredOrganisationResult registered = registrationService.register(request);

        RegistrationResponse response = new RegistrationResponse(
                "Verification code sent to your work email. Verify OTP to submit for Admin approval.",
                registered.organisationId(),
                registered.organisationName(),
                registered.organisationSlug(),
                registered.userId(),
                registered.administratorFullName(),
                registered.administratorEmail(),
                registered.role(),
                registered.status(),
                registered.leadId(),
                registered.devOtpPreview()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<OrganisationRegistrationService.VerificationStatusResult> verifyOtp(
            @Valid @RequestBody VerifyOtpRequest request
    ) {
        return ResponseEntity.ok(
                registrationService.verifyEmailOtp(request.email(), request.otp())
        );
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<ResendOtpResponse> resendOtp(
            @Valid @RequestBody ResendOtpRequest request
    ) {
        String devOtp = registrationService.resendVerificationOtp(request.email());
        return ResponseEntity.ok(
                new ResendOtpResponse("A new 6-digit verification code has been sent.", devOtp)
        );
    }

    public record RegistrationResponse(
            String message,
            UUID organisationId,
            String organisationName,
            String organisationSlug,
            UUID userId,
            String administratorFullName,
            String administratorEmail,
            String role,
            String status,
            UUID leadId,
            String devOtpPreview
    ) {
    }

    public record VerifyOtpRequest(
            @NotBlank(message = "Work email is required.") @Email String email,
            @NotBlank(message = "OTP is required.")
            @Pattern(regexp = "^\\d{6}$", message = "OTP must be a 6-digit code.")
            String otp
    ) {
    }

    public record ResendOtpRequest(
            @NotBlank(message = "Work email is required.") @Email String email
    ) {
    }

    public record ResendOtpResponse(String message, String devOtpPreview) {
    }
}
