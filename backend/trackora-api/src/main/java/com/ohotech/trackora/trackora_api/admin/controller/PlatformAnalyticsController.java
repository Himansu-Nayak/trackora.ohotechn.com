package com.ohotech.trackora.trackora_api.admin.controller;

import com.ohotech.trackora.trackora_api.billing.entity.Invoice;
import com.ohotech.trackora.trackora_api.billing.repository.InvoiceRepository;
import com.ohotech.trackora.trackora_api.billing.repository.OrganisationSubscriptionRepository;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.identity.repository.UserRepository;
import com.ohotech.trackora.trackora_api.leads.repository.LeadRepository;
import com.ohotech.trackora.trackora_api.organisation.entity.OrganisationStatus;
import com.ohotech.trackora.trackora_api.organisation.repository.OrganisationRepository;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;

@RestController
@RequestMapping("/api/v1/admin/analytics")
public class PlatformAnalyticsController {

    private final OrganisationRepository organisationRepository;
    private final UserRepository userRepository;
    private final LeadRepository leadRepository;
    private final OrganisationSubscriptionRepository subscriptionRepository;
    private final InvoiceRepository invoiceRepository;

    public PlatformAnalyticsController(
            OrganisationRepository organisationRepository,
            UserRepository userRepository,
            LeadRepository leadRepository,
            OrganisationSubscriptionRepository subscriptionRepository,
            InvoiceRepository invoiceRepository
    ) {
        this.organisationRepository = organisationRepository;
        this.userRepository = userRepository;
        this.leadRepository = leadRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.invoiceRepository = invoiceRepository;
    }

    @GetMapping
    public PlatformAnalyticsSummary getAnalytics(@AuthenticationPrincipal TrackoraPrincipal principal) {
        if (principal == null || principal.role() != UserRole.PLATFORM_SUPER_ADMIN) {
            throw new UnauthorizedException("Platform Super Admin privileges are required.");
        }

        long totalOrgs = organisationRepository.count();
        long activeOrgs = organisationRepository.countByStatus(OrganisationStatus.ACTIVE);
        long pendingApprovals = organisationRepository.countByStatus(OrganisationStatus.PENDING_APPROVAL);
        long totalUsers = userRepository.count();

        long totalLeads = leadRepository.count();
        long newLeads = leadRepository.countByStatus("NEW");
        long qualifiedLeads = leadRepository.countByStatus("QUALIFIED");
        long convertedLeads = leadRepository.countByStatus("CONVERTED");
        long lostLeads = leadRepository.countByStatus("LOST");

        BigDecimal conversionPct = totalLeads == 0
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.valueOf(convertedLeads)
                        .multiply(new BigDecimal("100"))
                        .divide(BigDecimal.valueOf(totalLeads), 2, RoundingMode.HALF_UP);

        long activeSubscriptions = subscriptionRepository.countByStatus("ACTIVE");
        long expiredSubscriptions = subscriptionRepository.countByStatus("EXPIRED");

        BigDecimal paidSum = invoiceRepository.sumPaidTotalInr();
        BigDecimal verifiedRevenueInr = (paidSum != null ? paidSum : BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        return new PlatformAnalyticsSummary(
                totalOrgs,
                activeOrgs,
                pendingApprovals,
                totalUsers,
                totalLeads,
                newLeads,
                qualifiedLeads,
                convertedLeads,
                lostLeads,
                conversionPct,
                activeSubscriptions,
                expiredSubscriptions,
                verifiedRevenueInr
        );
    }

    public record PlatformAnalyticsSummary(
            long totalOrganisations,
            long activeOrganisations,
            long pendingApprovals,
            long totalUsers,
            long totalLeads,
            long newLeads,
            long qualifiedLeads,
            long convertedLeads,
            long lostLeads,
            BigDecimal conversionPercentage,
            long activeSubscriptions,
            long expiredSubscriptions,
            BigDecimal verifiedRevenueInr
    ) {
    }
}
