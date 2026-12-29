package com.ohotech.trackora.trackora_api.leads.service;

import com.ohotech.trackora.trackora_api.audit.service.AuditLogService;
import com.ohotech.trackora.trackora_api.auth.service.EmailDeliveryService;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.identity.repository.UserRepository;
import com.ohotech.trackora.trackora_api.leads.entity.Lead;
import com.ohotech.trackora.trackora_api.leads.entity.LeadActivity;
import com.ohotech.trackora.trackora_api.leads.repository.LeadActivityRepository;
import com.ohotech.trackora.trackora_api.leads.repository.LeadRepository;
import com.ohotech.trackora.trackora_api.organisation.repository.OrganisationRepository;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class LeadManagementServiceTest {

    private LeadRepository leadRepository;
    private LeadActivityRepository activityRepository;
    private LeadManagementService service;
    private TrackoraPrincipal salesAdmin;

    @BeforeEach
    void setUp() {
        leadRepository = mock(LeadRepository.class);
        activityRepository = mock(LeadActivityRepository.class);
        service = new LeadManagementService(
                leadRepository,
                activityRepository,
                mock(UserRepository.class),
                mock(OrganisationRepository.class),
                mock(EmailDeliveryService.class),
                mock(AuditLogService.class)
        );
        salesAdmin = new TrackoraPrincipal(
                UUID.randomUUID(),
                null,
                "super@trackora.ohotechn.com",
                "Super Admin",
                UserRole.PLATFORM_SUPER_ADMIN
        );
        when(leadRepository.save(any(Lead.class))).thenAnswer(inv -> inv.getArgument(0));
        when(activityRepository.save(any(LeadActivity.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void shouldRejectLostStatusWithoutReason() {
        UUID leadId = UUID.randomUUID();
        Lead lead = new Lead("CONTACT_FORM", "Acme", "John", "john@acme.com", null, null, "Hello", "NEW");
        when(leadRepository.findById(leadId)).thenReturn(Optional.of(lead));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.updateStatus(leadId, "LOST", "HIGH", null, null, salesAdmin)
        );
    }

    @Test
    void shouldRejectInvalidTransitionFromConverted() {
        UUID leadId = UUID.randomUUID();
        Lead lead = new Lead("CONTACT_FORM", "Acme", "John", "john@acme.com", null, null, "Hello", "CONVERTED");
        when(leadRepository.findById(leadId)).thenReturn(Optional.of(lead));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.updateStatus(leadId, "NEW", null, null, null, salesAdmin)
        );
    }
}
