package com.ohotech.trackora.trackora_api.auth.repository;

import com.ohotech.trackora.trackora_api.auth.entity.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserSessionRepository extends JpaRepository<UserSession, UUID> {
    List<UserSession> findAllByUserIdOrderByCreatedAtDesc(UUID userId);
}
