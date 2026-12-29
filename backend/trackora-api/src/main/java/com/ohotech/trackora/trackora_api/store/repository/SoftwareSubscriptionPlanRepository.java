package com.ohotech.trackora.trackora_api.store.repository;

import com.ohotech.trackora.trackora_api.store.entity.SoftwareSubscriptionPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SoftwareSubscriptionPlanRepository extends JpaRepository<SoftwareSubscriptionPlan, UUID> {
    List<SoftwareSubscriptionPlan> findAllByProductIdAndActiveTrueOrderByBasePricePaiseAsc(UUID productId);
    List<SoftwareSubscriptionPlan> findAllByProductIdOrderByBasePricePaiseAsc(UUID productId);
    Optional<SoftwareSubscriptionPlan> findByCode(String code);
}
