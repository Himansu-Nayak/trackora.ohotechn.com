package com.ohotech.trackora.trackora_api.store.repository;

import com.ohotech.trackora.trackora_api.store.entity.SoftwareInstaller;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SoftwareInstallerRepository extends JpaRepository<SoftwareInstaller, UUID> {
    List<SoftwareInstaller> findAllByProductIdOrderByCreatedAtDesc(UUID productId);
    List<SoftwareInstaller> findAllByProductIdAndApprovalStatusOrderByCreatedAtDesc(UUID productId, String approvalStatus);
    List<SoftwareInstaller> findAllByOrderByCreatedAtDesc();
    Optional<SoftwareInstaller> findFirstByProductIdAndSha256Checksum(UUID productId, String sha256Checksum);
}
