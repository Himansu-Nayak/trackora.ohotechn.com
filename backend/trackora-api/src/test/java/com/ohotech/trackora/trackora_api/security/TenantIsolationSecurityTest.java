package com.ohotech.trackora.trackora_api.security;

import com.ohotech.trackora.trackora_api.admin.controller.AdminBillingController;
import com.ohotech.trackora.trackora_api.admin.controller.PlatformAnalyticsController;
import com.ohotech.trackora.trackora_api.audit.service.AuditLogService;
import com.ohotech.trackora.trackora_api.auth.service.EmailDeliveryService;
import com.ohotech.trackora.trackora_api.billing.controller.BillingController;
import com.ohotech.trackora.trackora_api.billing.entity.FinancialNote;
import com.ohotech.trackora.trackora_api.billing.repository.FinancialNoteRepository;
import com.ohotech.trackora.trackora_api.billing.repository.InvoiceRepository;
import com.ohotech.trackora.trackora_api.billing.repository.OrganisationSubscriptionRepository;
import com.ohotech.trackora.trackora_api.billing.repository.PaymentRecordRepository;
import com.ohotech.trackora.trackora_api.billing.repository.SubscriptionAuditLogRepository;
import com.ohotech.trackora.trackora_api.billing.repository.SubscriptionPlanRepository;
import com.ohotech.trackora.trackora_api.billing.repository.TrialHistoryRepository;
import com.ohotech.trackora.trackora_api.billing.service.BillingService;
import com.ohotech.trackora.trackora_api.billing.service.TrialService;
import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.identity.repository.UserRepository;
import com.ohotech.trackora.trackora_api.leads.controller.LeadManagementController;
import com.ohotech.trackora.trackora_api.leads.repository.LeadRepository;
import com.ohotech.trackora.trackora_api.leads.service.LeadManagementService;
import com.ohotech.trackora.trackora_api.organisation.controller.OrganisationManagementController;
import com.ohotech.trackora.trackora_api.organisation.repository.OrganisationRepository;
import com.ohotech.trackora.trackora_api.support.controller.SupportTicketController;
import com.ohotech.trackora.trackora_api.support.repository.SupportTicketMessageRepository;
import com.ohotech.trackora.trackora_api.support.repository.SupportTicketRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class TenantIsolationSecurityTest {

    @Test
    void shouldDenyCrossTenantSupportTicketAccess() {
        UUID orgA = UUID.randomUUID();
        UUID ticketBelongingToOrgB = UUID.randomUUID();

        SupportTicketRepository ticketRepo = mock(SupportTicketRepository.class);
        when(ticketRepo.findByIdAndOrganisationId(ticketBelongingToOrgB, orgA)).thenReturn(Optional.empty());

        SupportTicketController controller = new SupportTicketController(
                ticketRepo,
                mock(SupportTicketMessageRepository.class)
        );

        TrackoraPrincipal orgAAdmin = new TrackoraPrincipal(
                UUID.randomUUID(), orgA, "a@orga.com", "Admin A", UserRole.ORG_ADMIN
        );

        assertThrows(
                ResourceNotFoundException.class,
                () -> controller.listMessages(orgAAdmin, ticketBelongingToOrgB)
        );
    }

    @Test
    void shouldDenyCrossTenantBillingPaymentRecording() {
        UUID orgA = UUID.randomUUID();
        UUID invoiceOfOrgB = UUID.randomUUID();

        InvoiceRepository invoiceRepo = mock(InvoiceRepository.class);
        when(invoiceRepo.findByIdAndOrganisationId(invoiceOfOrgB, orgA)).thenReturn(Optional.empty());

        BillingService billingService = new BillingService(
                mock(SubscriptionPlanRepository.class),
                mock(OrganisationSubscriptionRepository.class),
                invoiceRepo,
                mock(PaymentRecordRepository.class),
                mock(AuditLogService.class),
                mock(EmailDeliveryService.class)
        );
        BillingController controller = new BillingController(
                billingService,
                mock(OrganisationSubscriptionRepository.class),
                invoiceRepo,
                mock(PaymentRecordRepository.class)
        );

        TrackoraPrincipal orgAAdmin = new TrackoraPrincipal(
                UUID.randomUUID(), orgA, "a@orga.com", "Admin A", UserRole.ORG_ADMIN
        );

        assertThrows(
                ResourceNotFoundException.class,
                () -> controller.recordPayment(orgAAdmin, new BillingController.RecordPaymentRequest(
                        invoiceOfOrgB, "MANUAL_NEFT", "VERIFIED", "REF-999"
                ))
        );
    }

    @Test
    void shouldDenyCrossTenantStaffStatusUpdate() {
        UUID orgA = UUID.randomUUID();
        UUID staffOfOrgB = UUID.randomUUID();

        UserRepository userRepo = mock(UserRepository.class);
        when(userRepo.findByIdAndOrganisationId(staffOfOrgB, orgA)).thenReturn(Optional.empty());

        OrganisationManagementController controller = new OrganisationManagementController(
                mock(OrganisationRepository.class),
                userRepo,
                mock(PasswordEncoder.class),
                mock(AuditLogService.class)
        );

        TrackoraPrincipal orgAAdmin = new TrackoraPrincipal(
                UUID.randomUUID(), orgA, "a@orga.com", "Admin A", UserRole.ORG_ADMIN
        );

        assertThrows(
                ResourceNotFoundException.class,
                () -> controller.updateStaffStatus(orgAAdmin, staffOfOrgB, new OrganisationManagementController.UpdateStaffStatusRequest("SUSPENDED"))
        );
    }

    @Test
    void shouldDenyCustomerOrgAdminFromPlatformAnalyticsAndCrmLeads() {
        TrackoraPrincipal orgAdmin = new TrackoraPrincipal(
                UUID.randomUUID(), UUID.randomUUID(), "a@orga.com", "Admin A", UserRole.ORG_ADMIN
        );

        PlatformAnalyticsController analyticsController = new PlatformAnalyticsController(
                mock(OrganisationRepository.class),
                mock(UserRepository.class),
                mock(LeadRepository.class),
                mock(OrganisationSubscriptionRepository.class),
                mock(InvoiceRepository.class)
        );
        LeadManagementController crmController = new LeadManagementController(mock(LeadManagementService.class));

        assertThrows(UnauthorizedException.class, () -> analyticsController.getAnalytics(orgAdmin));
        assertThrows(UnauthorizedException.class, () -> crmController.listLeads(orgAdmin, null, null, false));
    }

    @Test
    void shouldDenyCrossTenantPdfDownloadAndAdminFinancialOperations() {
        UUID orgA = UUID.randomUUID();
        UUID orgB = UUID.randomUUID();
        UUID invoiceOfOrgB = UUID.randomUUID();
        UUID noteOfOrgB = UUID.randomUUID();

        InvoiceRepository invoiceRepo = mock(InvoiceRepository.class);
        when(invoiceRepo.findByIdAndOrganisationId(invoiceOfOrgB, orgA)).thenReturn(Optional.empty());

        FinancialNoteRepository noteRepo = mock(FinancialNoteRepository.class);
        FinancialNote orgBNote = mock(FinancialNote.class);
        when(orgBNote.getOrganisationId()).thenReturn(orgB);
        when(noteRepo.findById(noteOfOrgB)).thenReturn(Optional.of(orgBNote));

        BillingController billingController = new BillingController(
                mock(BillingService.class),
                mock(OrganisationSubscriptionRepository.class),
                invoiceRepo,
                mock(PaymentRecordRepository.class)
        );
        billingController.setFinancialPdfSupport(noteRepo, null);

        TrackoraPrincipal orgAAdmin = new TrackoraPrincipal(
                UUID.randomUUID(), orgA, "a@orga.com", "Admin A", UserRole.ORG_ADMIN
        );

        assertThrows(ResourceNotFoundException.class, () -> billingController.downloadInvoicePdf(orgAAdmin, invoiceOfOrgB));
        assertThrows(ResourceNotFoundException.class, () -> billingController.downloadNotePdf(orgAAdmin, noteOfOrgB));

        AdminBillingController adminBillingController = new AdminBillingController(
                mock(OrganisationSubscriptionRepository.class),
                mock(PaymentRecordRepository.class),
                mock(TrialHistoryRepository.class),
                mock(SubscriptionAuditLogRepository.class),
                mock(TrialService.class),
                mock(AuditLogService.class)
        );
        assertThrows(UnauthorizedException.class, () -> adminBillingController.getFinancialSummary(orgAAdmin, null));
        assertThrows(UnauthorizedException.class, () -> adminBillingController.exportGstRegisterCsv(orgAAdmin, null));
        assertThrows(
                UnauthorizedException.class,
                () -> adminBillingController.issueCreditNote(
                        orgAAdmin, invoiceOfOrgB, new AdminBillingController.IssueFinancialNoteRequest(1000L, "Test", null)
                )
        );
    }
}
