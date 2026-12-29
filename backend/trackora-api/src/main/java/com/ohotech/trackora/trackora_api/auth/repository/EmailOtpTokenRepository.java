package com.ohotech.trackora.trackora_api.auth.repository;

import com.ohotech.trackora.trackora_api.auth.entity.EmailOtpToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface EmailOtpTokenRepository extends JpaRepository<EmailOtpToken, UUID> {
    Optional<EmailOtpToken> findFirstByEmailIgnoreCaseAndPurposeAndConsumedAtIsNullOrderByCreatedAtDesc(
            String email,
            String purpose
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE EmailOtpToken t SET t.consumedAt = :now WHERE t.id = :id AND t.consumedAt IS NULL")
    int consumeIfUnconsumed(@Param("id") UUID id, @Param("now") Instant now);
}
