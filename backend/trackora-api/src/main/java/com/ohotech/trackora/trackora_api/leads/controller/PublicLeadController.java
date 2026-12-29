package com.ohotech.trackora.trackora_api.leads.controller;

import com.ohotech.trackora.trackora_api.leads.entity.Lead;
import com.ohotech.trackora.trackora_api.leads.repository.LeadRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/leads")
public class PublicLeadController {

    private final LeadRepository leadRepository;

    public PublicLeadController(LeadRepository leadRepository) {
        this.leadRepository = leadRepository;
    }

    @PostMapping
    public ResponseEntity<LeadCreatedResponse> captureLead(@Valid @RequestBody CreateLeadRequest request) {
        String source = normalizeSource(request.source());
        Lead saved = leadRepository.save(
                new Lead(
                        source,
                        request.organisationName().trim(),
                        request.fullName().trim(),
                        request.email().trim().toLowerCase(Locale.ROOT),
                        request.phone() != null ? request.phone().trim() : null,
                        request.planInterest() != null ? request.planInterest().trim() : null,
                        request.message() != null ? request.message().trim() : null,
                        "NEW"
                )
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new LeadCreatedResponse(
                        saved.getId(),
                        "Your inquiry has been logged. Our team will reach out shortly."
                )
        );
    }

    private String normalizeSource(String source) {
        if (source == null || source.isBlank()) {
            return "CONTACT_FORM";
        }
        String upper = source.trim().toUpperCase(Locale.ROOT);
        if ("PRICING_INQUIRY".equals(upper) || "REGISTRATION".equals(upper)) {
            return upper;
        }
        return "CONTACT_FORM";
    }

    public record CreateLeadRequest(
            String source,
            @NotBlank(message = "Organisation name is required.") @Size(max = 150) String organisationName,
            @NotBlank(message = "Full name is required.") @Size(max = 150) String fullName,
            @NotBlank(message = "Work email is required.") @Email String email,
            @Size(max = 40) String phone,
            @Size(max = 80) String planInterest,
            @Size(max = 1000) String message
    ) {
    }

    public record LeadCreatedResponse(UUID leadId, String message) {
    }
}
