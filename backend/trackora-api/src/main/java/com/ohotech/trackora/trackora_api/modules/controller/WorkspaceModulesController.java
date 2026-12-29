package com.ohotech.trackora.trackora_api.modules.controller;

import com.ohotech.trackora.trackora_api.billing.service.SubscriptionEntitlementService;
import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.directory.repository.DepartmentRepository;
import com.ohotech.trackora.trackora_api.directory.repository.DeviceRepository;
import com.ohotech.trackora.trackora_api.directory.repository.EmployeeRepository;
import com.ohotech.trackora.trackora_api.modules.entity.ActivityRecord;
import com.ohotech.trackora.trackora_api.modules.entity.AnalyticsSnapshot;
import com.ohotech.trackora.trackora_api.modules.entity.PolicyRule;
import com.ohotech.trackora.trackora_api.modules.entity.SecurityIncident;
import com.ohotech.trackora.trackora_api.modules.repository.ActivityRecordRepository;
import com.ohotech.trackora.trackora_api.modules.repository.AnalyticsSnapshotRepository;
import com.ohotech.trackora.trackora_api.modules.repository.PolicyRuleRepository;
import com.ohotech.trackora.trackora_api.modules.repository.SecurityIncidentRepository;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class WorkspaceModulesController {

        private final EmployeeRepository employeeRepository;
        private final DepartmentRepository departmentRepository;
        private final DeviceRepository deviceRepository;
        private final ActivityRecordRepository activityRecordRepository;
        private final PolicyRuleRepository policyRuleRepository;
        private final SecurityIncidentRepository securityIncidentRepository;
        private final AnalyticsSnapshotRepository analyticsSnapshotRepository;
        private final SubscriptionEntitlementService entitlementService;

        public WorkspaceModulesController(
                        EmployeeRepository employeeRepository,
                        DepartmentRepository departmentRepository,
                        DeviceRepository deviceRepository,
                        ActivityRecordRepository activityRecordRepository,
                        PolicyRuleRepository policyRuleRepository,
                        SecurityIncidentRepository securityIncidentRepository,
                        AnalyticsSnapshotRepository analyticsSnapshotRepository) {
                this(
                                employeeRepository,
                                departmentRepository,
                                deviceRepository,
                                activityRecordRepository,
                                policyRuleRepository,
                                securityIncidentRepository,
                                analyticsSnapshotRepository,
                                null);
        }

        @Autowired
        public WorkspaceModulesController(
                        EmployeeRepository employeeRepository,
                        DepartmentRepository departmentRepository,
                        DeviceRepository deviceRepository,
                        ActivityRecordRepository activityRecordRepository,
                        PolicyRuleRepository policyRuleRepository,
                        SecurityIncidentRepository securityIncidentRepository,
                        AnalyticsSnapshotRepository analyticsSnapshotRepository,
                        SubscriptionEntitlementService entitlementService) {
                this.employeeRepository = employeeRepository;
                this.departmentRepository = departmentRepository;
                this.deviceRepository = deviceRepository;
                this.activityRecordRepository = activityRecordRepository;
                this.policyRuleRepository = policyRuleRepository;
                this.securityIncidentRepository = securityIncidentRepository;
                this.analyticsSnapshotRepository = analyticsSnapshotRepository;
                this.entitlementService = entitlementService;
        }

        @GetMapping("/dashboard/summary")
        public DashboardSummaryResponse getDashboardSummary(
                        @AuthenticationPrincipal TrackoraPrincipal principal) {
                UUID orgId = requireOrgId(principal);
                return new DashboardSummaryResponse(
                                employeeRepository.countByOrganisationId(orgId),
                                departmentRepository.countByOrganisationId(orgId),
                                deviceRepository.countByOrganisationId(orgId),
                                activityRecordRepository.countByOrganisationId(orgId),
                                policyRuleRepository.countByOrganisationIdAndEnabledTrue(orgId),
                                securityIncidentRepository.countByOrganisationIdAndStatusNot(orgId, "RESOLVED"));
        }

        @GetMapping("/modules/activity")
        public List<ActivityRecord> listActivity(@AuthenticationPrincipal TrackoraPrincipal principal) {
                return activityRecordRepository
                                .findAllByOrganisationIdOrderByRecordedAtDesc(requireReadEntitledOrgId(principal));
        }

        @PostMapping("/modules/activity")
        public ResponseEntity<ActivityRecord> createActivity(
                        @AuthenticationPrincipal TrackoraPrincipal principal,
                        @Valid @RequestBody CreateActivityRequest request) {
                UUID orgId = requireEntitledOrgId(principal);
                ActivityRecord saved = activityRecordRepository.save(
                                new ActivityRecord(
                                                orgId,
                                                request.employeeId(),
                                                request.deviceId(),
                                                request.activityType().trim().toUpperCase(),
                                                request.category().trim(),
                                                request.summary().trim(),
                                                request.activeMinutes(),
                                                request.ethicalScore()));
                return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        }

        @GetMapping("/modules/controls")
        public List<PolicyRule> listPolicies(@AuthenticationPrincipal TrackoraPrincipal principal) {
                return policyRuleRepository
                                .findAllByOrganisationIdOrderByCreatedAtDesc(requireReadEntitledOrgId(principal));
        }

        @PostMapping("/modules/controls")
        public ResponseEntity<PolicyRule> createPolicy(
                        @AuthenticationPrincipal TrackoraPrincipal principal,
                        @Valid @RequestBody CreatePolicyRequest request) {
                UUID orgId = requireEntitledOrgId(principal);
                PolicyRule saved = policyRuleRepository.save(
                                new PolicyRule(
                                                orgId,
                                                request.name().trim(),
                                                request.ruleType().trim().toUpperCase(),
                                                request.targetPattern().trim(),
                                                request.action().trim().toUpperCase()));
                return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        }

        @PatchMapping("/modules/controls/{id}/toggle")
        public PolicyRule togglePolicy(
                        @AuthenticationPrincipal TrackoraPrincipal principal,
                        @PathVariable UUID id) {
                UUID orgId = requireEntitledOrgId(principal);
                PolicyRule rule = policyRuleRepository.findByIdAndOrganisationId(id, orgId)
                                .orElseThrow(() -> new ResourceNotFoundException("Policy rule not found."));
                rule.setEnabled(!rule.isEnabled());
                return policyRuleRepository.save(rule);
        }

        @GetMapping({ "/modules/red-alert", "/modules/trackora-alert" })
        public List<SecurityIncident> listIncidents(@AuthenticationPrincipal TrackoraPrincipal principal) {
                return securityIncidentRepository
                                .findAllByOrganisationIdOrderByDetectedAtDesc(requireReadEntitledOrgId(principal));
        }

        @PostMapping({ "/modules/red-alert", "/modules/trackora-alert" })
        public ResponseEntity<SecurityIncident> createIncident(
                        @AuthenticationPrincipal TrackoraPrincipal principal,
                        @Valid @RequestBody CreateIncidentRequest request) {
                UUID orgId = requireEntitledOrgId(principal);
                SecurityIncident saved = securityIncidentRepository.save(
                                new SecurityIncident(
                                                orgId,
                                                request.deviceId(),
                                                request.employeeId(),
                                                request.severity().trim().toUpperCase(),
                                                request.category().trim(),
                                                request.title().trim(),
                                                request.description().trim()));
                return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        }

        @PatchMapping({ "/modules/red-alert/{id}/status", "/modules/trackora-alert/{id}/status" })
        public SecurityIncident updateIncidentStatus(
                        @AuthenticationPrincipal TrackoraPrincipal principal,
                        @PathVariable UUID id,
                        @Valid @RequestBody UpdateIncidentStatusRequest request) {
                UUID orgId = requireOrgId(principal);
                SecurityIncident incident = securityIncidentRepository.findByIdAndOrganisationId(id, orgId)
                                .orElseThrow(() -> new ResourceNotFoundException("Security incident not found."));
                incident.setStatus(request.status().trim().toUpperCase());
                return securityIncidentRepository.save(incident);
        }

        @GetMapping("/modules/analytics")
        public List<AnalyticsSnapshot> listAnalytics(@AuthenticationPrincipal TrackoraPrincipal principal) {
                return analyticsSnapshotRepository.findAllByOrganisationIdOrderByCreatedAtDesc(requireOrgId(principal));
        }

        private UUID requireReadEntitledOrgId(TrackoraPrincipal principal) {
                UUID orgId = requireOrgId(principal);
                if (entitlementService != null) {
                        entitlementService.requireReadEntitlement(orgId);
                }
                return orgId;
        }

        private UUID requireEntitledOrgId(TrackoraPrincipal principal) {
                UUID orgId = requireOrgId(principal);
                if (entitlementService != null) {
                        entitlementService.requireActiveEntitlement(orgId);
                }
                return orgId;
        }

        private UUID requireOrgId(TrackoraPrincipal principal) {
                if (principal == null || principal.organisationId() == null) {
                        throw new UnauthorizedException("Organisation context is required.");
                }
                return principal.organisationId();
        }

        public record DashboardSummaryResponse(
                        long totalEmployees,
                        long totalDepartments,
                        long totalDevices,
                        long totalActivityRecords,
                        long activePolicyCount,
                        long openSecurityIncidents) {
        }

        public record CreateActivityRequest(
                        @NotNull(message = "Employee ID is required.") UUID employeeId,
                        UUID deviceId,
                        @NotBlank(message = "Activity type is required.") String activityType,
                        @NotBlank(message = "Category is required.") String category,
                        @NotBlank(message = "Summary is required.") String summary,
                        @Min(0) int activeMinutes,
                        @Min(0) @Max(100) int ethicalScore) {
        }

        public record CreatePolicyRequest(
                        @NotBlank(message = "Policy name is required.") String name,
                        @NotBlank(message = "Rule type is required.") String ruleType,
                        @NotBlank(message = "Target pattern is required.") String targetPattern,
                        @NotBlank(message = "Action is required.") String action) {
        }

        public record CreateIncidentRequest(
                        UUID deviceId,
                        UUID employeeId,
                        @NotBlank(message = "Severity is required.") String severity,
                        @NotBlank(message = "Category is required.") String category,
                        @NotBlank(message = "Title is required.") String title,
                        @NotBlank(message = "Description is required.") String description) {
        }

        public record UpdateIncidentStatusRequest(
                        @NotBlank(message = "Status is required.") String status) {
        }
}
