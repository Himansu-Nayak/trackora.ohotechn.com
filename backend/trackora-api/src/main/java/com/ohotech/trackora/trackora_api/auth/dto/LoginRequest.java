package com.ohotech.trackora.trackora_api.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Work email is required.")
        @Email(message = "Enter a valid work email address.")
        String email,

        @NotBlank(message = "Password is required.")
        String password
) {
}
