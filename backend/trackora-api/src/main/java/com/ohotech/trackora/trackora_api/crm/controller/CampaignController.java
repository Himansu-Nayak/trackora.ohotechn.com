package com.ohotech.trackora.trackora_api.crm.controller;

import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.crm.entity.Campaign;
import com.ohotech.trackora.trackora_api.crm.repository.CampaignRepository;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.leads.entity.Lead;
import com.ohotech.trackora.trackora_api.leads.repository.LeadRepository;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/crm/campaigns")
public class CampaignController {

    private final CampaignRepository campaignRepository;
    private final LeadRepository leadRepository;

    public CampaignController(CampaignRepository campaignRepository, LeadRepository leadRepository) {
        this.campaignRepository = campaignRepository;
        this.leadRepository = leadRepository;
    }

    @GetMapping
    public List<CampaignPerformanceView> listCampaigns(@AuthenticationPrincipal TrackoraPrincipal principal) {
        requireCrmAccess(principal);
        List<Lead> allLeads = leadRepository.findAllByOrderByCreatedAtDesc();
        return campaignRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(c -> {
                    long leadsCount = allLeads.stream().filter(l -> c.getId().equals(l.getCampaignId())).count();
                    long converted = allLeads.stream().filter(l -> c.getId().equals(l.getCampaignId()) && "CONVERTED".equals(l.getStatus())).count();
                    BigDecimal cpl = leadsCount > 0 && c.getBudgetInr().compareTo(BigDecimal.ZERO) > 0
                            ? c.getBudgetInr().divide(BigDecimal.valueOf(leadsCount), 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
                    return new CampaignPerformanceView(
                            c.getId(), c.getName(), c.getSource(), c.getBudgetInr(), c.getStatus(), leadsCount, converted, cpl
                    );
                })
                .toList();
    }

    @PostMapping
    public ResponseEntity<Campaign> createCampaign(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @Valid @RequestBody CreateCampaignRequest request
    ) {
        requireCrmAccess(principal);
        Campaign saved = campaignRepository.save(
                new Campaign(
                        request.name().trim(),
                        request.source().trim().toUpperCase(),
                        request.budgetInr().setScale(2, RoundingMode.HALF_UP),
                        request.startsAt(),
                        request.endsAt(),
                        principal.userId()
                )
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    private void requireCrmAccess(TrackoraPrincipal principal) {
        if (principal == null || (principal.role() != UserRole.PLATFORM_SUPER_ADMIN && principal.role() != UserRole.SALES_MANAGER)) {
            throw new UnauthorizedException("CRM Manager or Super Admin privileges are required.");
        }
    }

    public record CreateCampaignRequest(
            @NotBlank String name,
            @NotBlank String source,
            @NotNull @DecimalMin("0.00") BigDecimal budgetInr,
            Instant startsAt,
            Instant endsAt
    ) {
    }

    public record CampaignPerformanceView(
            UUID id,
            String name,
            String source,
            BigDecimal budgetInr,
            String status,
            long attributedLeads,
            long convertedLeads,
            BigDecimal costPerLeadInr
    ) {
    }
}
