package com.ohotech.trackora.trackora_api.registration.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterOrganisationRequest(

        @NotBlank(message = "Organisation name is required.")
        @Size(min = 2, max = 150,
                message = "Organisation name must be between 2 and 150 characters.")
        String organisationName,

        @NotBlank(message = "Administrator full name is required.")
        @Size(min = 2, max = 150,
                message = "Administrator name must be between 2 and 150 characters.")
        String fullName,

        @NotBlank(message = "Work email is required.")
        @Email(message = "Enter a valid work email address.")
        @Size(max = 255,
                message = "Email must not exceed 255 characters.")
        String email,

        @NotBlank(message = "Password is required.")
        @Size(min = 12, max = 128,
                message = "Password must be between 12 and 128 characters.")
        String password,

        @AssertTrue(message = "You must accept the terms and authorised organisational use.")
        boolean acceptedTerms

) {

    @Override
    public String toString() {
        return "RegisterOrganisationRequest[" +
                "organisationName='" + organisationName + '\'' +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", password=[REDACTED]" +
                ", acceptedTerms=" + acceptedTerms +
                ']';
    }
}