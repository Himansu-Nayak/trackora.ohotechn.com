package com.ohotech.trackora.trackora_api.store.repository;

import com.ohotech.trackora.trackora_api.store.entity.SoftwareOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SoftwareOrderItemRepository extends JpaRepository<SoftwareOrderItem, UUID> {
    List<SoftwareOrderItem> findAllByOrderId(UUID orderId);
}
