package com.ohotech.trackora.trackora_api.security;

import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class JwtTokenService {

    private static final String HMAC_ALG = "HmacSHA256";
    private static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder URL_DECODER = Base64.getUrlDecoder();

    private final byte[] secretBytes;
    private final long expirationSeconds;
    private final ObjectMapper objectMapper;

    public JwtTokenService(
            @Value("${trackora.security.jwt-secret}") String secret,
            @Value("${trackora.security.jwt-expiration-seconds:86400}") long expirationSeconds,
            ObjectMapper objectMapper
    ) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("JWT secret must be at least 32 bytes.");
        }
        this.secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.expirationSeconds = expirationSeconds;
        this.objectMapper = objectMapper;
    }

    public String generateToken(TrackoraPrincipal principal) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(expirationSeconds);

        Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");
        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("sub", principal.userId().toString());
        if (principal.organisationId() != null) {
            claims.put("orgId", principal.organisationId().toString());
        }
        if (principal.sessionId() != null) {
            claims.put("jti", principal.sessionId().toString());
        }
        claims.put("email", principal.email());
        claims.put("name", principal.fullName());
        claims.put("role", principal.role().name());
        claims.put("iat", now.getEpochSecond());
        claims.put("exp", exp.getEpochSecond());

        String encodedHeader = encodeJson(header);
        String encodedPayload = encodeJson(claims);
        String signingInput = encodedHeader + "." + encodedPayload;
        String signature = sign(signingInput);

        return signingInput + "." + signature;
    }

    public Optional<TrackoraPrincipal> parseAndValidate(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return Optional.empty();
        }

        String signingInput = parts[0] + "." + parts[1];
        String expectedSignature = sign(signingInput);

        if (!MessageDigest.isEqual(
                expectedSignature.getBytes(StandardCharsets.UTF_8),
                parts[2].getBytes(StandardCharsets.UTF_8)
        )) {
            return Optional.empty();
        }

        try {
            byte[] payloadBytes = URL_DECODER.decode(parts[1]);
            Map<String, Object> claims = objectMapper.readValue(
                    payloadBytes,
                    new TypeReference<>() {}
            );

            Object expRaw = claims.get("exp");
            if (!(expRaw instanceof Number expNum)) {
                return Optional.empty();
            }
            if (Instant.now().getEpochSecond() >= expNum.longValue()) {
                return Optional.empty();
            }

            UUID userId = UUID.fromString(String.valueOf(claims.get("sub")));
            Object orgIdRaw = claims.get("orgId");
            UUID organisationId = orgIdRaw != null ? UUID.fromString(String.valueOf(orgIdRaw)) : null;
            Object jtiRaw = claims.get("jti");
            UUID sessionId = jtiRaw != null ? UUID.fromString(String.valueOf(jtiRaw)) : null;
            String email = String.valueOf(claims.get("email"));
            String fullName = String.valueOf(claims.get("name"));
            UserRole role = UserRole.valueOf(String.valueOf(claims.get("role")));

            return Optional.of(new TrackoraPrincipal(userId, organisationId, email, fullName, role, sessionId));
        } catch (Exception ex) {
            return Optional.empty();
        }
    }

    private String encodeJson(Map<String, Object> data) {
        byte[] jsonBytes = objectMapper.writeValueAsBytes(data);
        return URL_ENCODER.encodeToString(jsonBytes);
    }

    private String sign(String signingInput) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALG);
            mac.init(new SecretKeySpec(secretBytes, HMAC_ALG));
            byte[] raw = mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8));
            return URL_ENCODER.encodeToString(raw);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to sign JWT token", ex);
        }
    }
}
