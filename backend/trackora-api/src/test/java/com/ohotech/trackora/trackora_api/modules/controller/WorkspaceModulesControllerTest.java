package com.ohotech.trackora.trackora_api.modules.controller;

import com.ohotech.trackora.trackora_api.common.exception.GlobalExceptionHandler;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.directory.repository.DepartmentRepository;
import com.ohotech.trackora.trackora_api.directory.repository.DeviceRepository;
import com.ohotech.trackora.trackora_api.directory.repository.EmployeeRepository;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.modules.repository.ActivityRecordRepository;
import com.ohotech.trackora.trackora_api.modules.repository.AnalyticsSnapshotRepository;
import com.ohotech.trackora.trackora_api.modules.repository.PolicyRuleRepository;
import com.ohotech.trackora.trackora_api.modules.repository.SecurityIncidentRepository;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WorkspaceModulesControllerTest {

    private EmployeeRepository employeeRepository;
    private DepartmentRepository departmentRepository;
    private DeviceRepository deviceRepository;
    private ActivityRecordRepository activityRecordRepository;
    private PolicyRuleRepository policyRuleRepository;
    private SecurityIncidentRepository securityIncidentRepository;
    private AnalyticsSnapshotRepository analyticsSnapshotRepository;
    private WorkspaceModulesController controller;

    @BeforeEach
    void setUp() {
        employeeRepository = mock(EmployeeRepository.class);
        departmentRepository = mock(DepartmentRepository.class);
        deviceRepository = mock(DeviceRepository.class);
        activityRecordRepository = mock(ActivityRecordRepository.class);
        policyRuleRepository = mock(PolicyRuleRepository.class);
        securityIncidentRepository = mock(SecurityIncidentRepository.class);
        analyticsSnapshotRepository = mock(AnalyticsSnapshotRepository.class);

        controller = new WorkspaceModulesController(
                employeeRepository,
                departmentRepository,
                deviceRepository,
                activityRecordRepository,
                policyRuleRepository,
                securityIncidentRepository,
                analyticsSnapshotRepository
        );
    }

    @Test
    void shouldScopeDashboardSummaryToPrincipalOrganisation() {
        UUID orgId = UUID.randomUUID();
        TrackoraPrincipal principal = new TrackoraPrincipal(
                UUID.randomUUID(),
                orgId,
                "admin@acme.com",
                "Himansu Nayak",
                UserRole.ORG_ADMIN
        );

        when(employeeRepository.countByOrganisationId(orgId)).thenReturn(12L);
        when(departmentRepository.countByOrganisationId(orgId)).thenReturn(4L);
        when(deviceRepository.countByOrganisationId(orgId)).thenReturn(15L);
        when(activityRecordRepository.countByOrganisationId(orgId)).thenReturn(120L);
        when(policyRuleRepository.countByOrganisationIdAndEnabledTrue(orgId)).thenReturn(6L);
        when(securityIncidentRepository.countByOrganisationIdAndStatusNot(orgId, "RESOLVED")).thenReturn(2L);

        var summary = controller.getDashboardSummary(principal);

        assertEquals(12L, summary.totalEmployees());
        assertEquals(4L, summary.totalDepartments());
        assertEquals(15L, summary.totalDevices());
        assertEquals(120L, summary.totalActivityRecords());
        assertEquals(6L, summary.activePolicyCount());
        assertEquals(2L, summary.openSecurityIncidents());
    }

    @Test
    void shouldRejectDashboardSummaryWithoutOrganisationContext() {
        TrackoraPrincipal superAdminWithoutOrg = new TrackoraPrincipal(
                UUID.randomUUID(),
                null,
                "root@trackora.ohotechn.com",
                "Platform Admin",
                UserRole.PLATFORM_SUPER_ADMIN
        );

        assertThrows(
                UnauthorizedException.class,
                () -> controller.getDashboardSummary(superAdminWithoutOrg)
        );
    }
}
