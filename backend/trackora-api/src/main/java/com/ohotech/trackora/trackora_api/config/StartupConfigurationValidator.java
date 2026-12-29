package com.ohotech.trackora.trackora_api.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class StartupConfigurationValidator {

    private static final Logger log = LoggerFactory.getLogger(StartupConfigurationValidator.class);
    private static final String DEV_JWT_DEFAULT = "trackora-local-dev-jwt-secret-key-min-32-bytes";

    private final String jwtSecret;
    private final boolean exposeDevOtp;
    private final String resendApiKey;
    private final String mailHost;
    private final String storeEncKey;
    private final String storeHmacKey;

    public StartupConfigurationValidator(
            @Value("${trackora.security.jwt-secret}") String jwtSecret,
            @Value("${trackora.security.expose-dev-otp:true}") boolean exposeDevOtp,
            @Value("${trackora.mail.resend-api-key:}") String resendApiKey,
            @Value("${spring.mail.host:}") String mailHost,
            @Value("${trackora.store.license-encryption-key:}") String storeEncKey,
            @Value("${trackora.store.license-hmac-key:}") String storeHmacKey
    ) {
        this.jwtSecret = jwtSecret;
        this.exposeDevOtp = exposeDevOtp;
        this.resendApiKey = resendApiKey;
        this.mailHost = mailHost;
        this.storeEncKey = storeEncKey;
        this.storeHmacKey = storeHmacKey;
    }

    @PostConstruct
    public void validateConfigurationPresence() {
        if (DEV_JWT_DEFAULT.equals(jwtSecret)) {
            log.warn("SECURITY NOTICE: Using default development JWT_SECRET. Override JWT_SECRET before production.");
        }
        if (exposeDevOtp) {
            log.warn("SECURITY NOTICE: EXPOSE_DEV_OTP is enabled. Set EXPOSE_DEV_OTP=false in production.");
        }
        boolean mailConfigured = (resendApiKey != null && !resendApiKey.isBlank())
                || (mailHost != null && !mailHost.isBlank());
        if (!mailConfigured) {
            log.warn("MAIL NOTICE: Neither RESEND_API_KEY nor MAIL_HOST is configured. Outbox emails will queue/retry.");
        }
        if (storeEncKey == null || storeEncKey.isBlank() || storeHmacKey == null || storeHmacKey.isBlank()) {
            log.warn("STORE NOTICE: STORE_LICENSE_ENC_KEY / STORE_LICENSE_HMAC_KEY not configured. License encryption & delivery will fail closed.");
        }
    }
}
