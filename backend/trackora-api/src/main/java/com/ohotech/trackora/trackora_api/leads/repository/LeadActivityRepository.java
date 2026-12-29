package com.ohotech.trackora.trackora_api.leads.repository;

import com.ohotech.trackora.trackora_api.leads.entity.LeadActivity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LeadActivityRepository extends JpaRepository<LeadActivity, UUID> {
    List<LeadActivity> findAllByLeadIdOrderByCreatedAtDesc(UUID leadId);
}
