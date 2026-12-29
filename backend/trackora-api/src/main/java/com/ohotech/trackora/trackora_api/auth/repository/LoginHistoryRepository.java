package com.ohotech.trackora.trackora_api.auth.repository;

import com.ohotech.trackora.trackora_api.auth.entity.LoginHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface LoginHistoryRepository extends JpaRepository<LoginHistory, UUID> {
    long countByEmailIgnoreCaseAndSuccessFalseAndCreatedAtAfter(String email, Instant after);
    List<LoginHistory> findTop50ByOrderByCreatedAtDesc();
}
