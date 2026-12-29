package com.ohotech.trackora.trackora_api.store.repository;

import com.ohotech.trackora.trackora_api.store.entity.SoftwareLicenseActivation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SoftwareLicenseActivationRepository extends JpaRepository<SoftwareLicenseActivation, UUID> {
    List<SoftwareLicenseActivation> findAllByAssignmentIdOrderByLastCheckedAtDesc(UUID assignmentId);
}
