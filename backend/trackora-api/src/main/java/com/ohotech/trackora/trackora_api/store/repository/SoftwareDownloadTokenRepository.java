package com.ohotech.trackora.trackora_api.store.repository;

import com.ohotech.trackora.trackora_api.store.entity.SoftwareDownloadToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SoftwareDownloadTokenRepository extends JpaRepository<SoftwareDownloadToken, UUID> {
    Optional<SoftwareDownloadToken> findByToken(String token);
}
