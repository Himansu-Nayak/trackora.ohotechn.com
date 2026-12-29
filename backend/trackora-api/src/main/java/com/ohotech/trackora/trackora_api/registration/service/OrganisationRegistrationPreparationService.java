
package com.ohotech.trackora.trackora_api.registration.service;

import com.ohotech.trackora.trackora_api.registration.dto.RegisterOrganisationRequest;
import com.ohotech.trackora.trackora_api.registration.util.OrganisationSlugGenerator;
import com.ohotech.trackora.trackora_api.registration.util.RegistrationInputNormalizer;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OrganisationRegistrationPreparationService {

    private final Validator validator;
    private final PasswordEncoder passwordEncoder;

    public OrganisationRegistrationPreparationService(
            Validator validator,
            PasswordEncoder passwordEncoder
    ) {
        this.validator = validator;
        this.passwordEncoder = passwordEncoder;
    }

    public PreparedOrganisationRegistration prepare(
            RegisterOrganisationRequest request
    ) {
        RegisterOrganisationRequest normalized =
                RegistrationInputNormalizer.normalize(request);

        Set<ConstraintViolation<RegisterOrganisationRequest>> violations =
                validator.validate(normalized);

        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining("; "));

            throw new IllegalArgumentException(message);
        }

        String slug = OrganisationSlugGenerator.generate(
                normalized.organisationName()
        );

        String passwordHash = passwordEncoder.encode(
                normalized.password()
        );

        return new PreparedOrganisationRegistration(
                normalized.organisationName(),
                slug,
                normalized.fullName(),
                normalized.email(),
                passwordHash
        );
    }
}