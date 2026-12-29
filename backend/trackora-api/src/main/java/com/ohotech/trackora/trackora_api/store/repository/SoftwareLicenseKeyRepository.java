package com.ohotech.trackora.trackora_api.store.repository;

import com.ohotech.trackora.trackora_api.store.entity.SoftwareLicenseKey;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SoftwareLicenseKeyRepository extends JpaRepository<SoftwareLicenseKey, UUID> {

    boolean existsByHmacFingerprint(String hmacFingerprint);

    boolean existsByHmacFingerprintIn(Collection<String> hmacFingerprints);

    long countByStatus(String status);

    long countByProductIdAndStatus(UUID productId, String status);

    List<SoftwareLicenseKey> findAllByOrderByCreatedAtDesc();
    List<SoftwareLicenseKey> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query(
            value = "SELECT * FROM software_license_keys "
                    + "WHERE product_id = :productId "
                    + "AND (CAST(:variantId AS uuid) IS NULL OR variant_id = CAST(:variantId AS uuid)) "
                    + "AND (CAST(:planId AS uuid) IS NULL OR plan_id = CAST(:planId AS uuid)) "
                    + "AND status = 'AVAILABLE' "
                    + "ORDER BY created_at ASC LIMIT 1 FOR UPDATE SKIP LOCKED",
            nativeQuery = true
    )
    Optional<SoftwareLicenseKey> lockNextAvailableKey(
            @Param("productId") UUID productId,
            @Param("variantId") UUID variantId,
            @Param("planId") UUID planId
    );
}
