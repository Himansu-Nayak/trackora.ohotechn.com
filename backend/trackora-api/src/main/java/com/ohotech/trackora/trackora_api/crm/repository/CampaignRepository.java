package com.ohotech.trackora.trackora_api.crm.repository;

import com.ohotech.trackora.trackora_api.crm.entity.Campaign;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CampaignRepository extends JpaRepository<Campaign, UUID> {
    List<Campaign> findAllByOrderByCreatedAtDesc();
}
