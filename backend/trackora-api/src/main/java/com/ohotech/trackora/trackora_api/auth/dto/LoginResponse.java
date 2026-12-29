package com.ohotech.trackora.trackora_api.auth.dto;

public record LoginResponse(
        String token,
        AuthUserResponse user
) {
}
