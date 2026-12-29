package com.ohotech.trackora.trackora_api.organisation.controller;

import com.ohotech.trackora.trackora_api.audit.service.AuditLogService;
import com.ohotech.trackora.trackora_api.auth.entity.UserSession;
import com.ohotech.trackora.trackora_api.auth.repository.UserSessionRepository;
import com.ohotech.trackora.trackora_api.billing.service.SubscriptionEntitlementService;
import com.ohotech.trackora.trackora_api.common.exception.DuplicateResourceException;
import com.ohotech.trackora.trackora_api.common.exception.ResourceNotFoundException;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.identity.entity.User;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import com.ohotech.trackora.trackora_api.identity.entity.UserStatus;
import com.ohotech.trackora.trackora_api.identity.repository.UserRepository;
import com.ohotech.trackora.trackora_api.organisation.entity.Organisation;
import com.ohotech.trackora.trackora_api.organisation.repository.OrganisationRepository;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organisation")
public class OrganisationManagementController {

    private final OrganisationRepository organisationRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;
    private final SubscriptionEntitlementService entitlementService;
    private final UserSessionRepository sessionRepository;

    public OrganisationManagementController(
            OrganisationRepository organisationRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuditLogService auditLogService
    ) {
        this(organisationRepository, userRepository, passwordEncoder, auditLogService, null, null);
    }

    @org.springframework.beans.factory.annotation.Autowired
    public OrganisationManagementController(
            OrganisationRepository organisationRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuditLogService auditLogService,
            SubscriptionEntitlementService entitlementService,
            UserSessionRepository sessionRepository
    ) {
        this.organisationRepository = organisationRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogService = auditLogService;
        this.entitlementService = entitlementService;
        this.sessionRepository = sessionRepository;
    }

    @GetMapping("/profile")
    public Organisation getProfile(@AuthenticationPrincipal TrackoraPrincipal principal) {
        UUID orgId = requireOrgAdminOrMember(principal);
        return organisationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organisation not found."));
    }

    @PatchMapping("/profile")
    @Transactional
    public Organisation updateProfile(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @RequestBody UpdateProfileRequest request
    ) {
        UUID orgId = requireOrgAdmin(principal);
        if (entitlementService != null) {
            entitlementService.requireActiveEntitlement(orgId);
        }
        Organisation org = organisationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organisation not found."));
        if (request.name() != null && !request.name().isBlank()) {
            org.setName(request.name().trim());
        }
        if (request.industry() != null) {
            org.setIndustry(request.industry().trim());
        }
        if (request.phone() != null) {
            org.setPhone(request.phone().trim());
        }
        if (request.address() != null) {
            org.setAddress(request.address().trim());
        }
        Organisation saved = organisationRepository.save(org);
        auditLogService.record(orgId, principal.userId(), principal.email(), "ORG_PROFILE_UPDATED", "ORGANISATION", orgId.toString(), "Profile updated");
        return saved;
    }

    @GetMapping("/staff")
    public List<StaffSummary> listStaff(@AuthenticationPrincipal TrackoraPrincipal principal) {
        UUID orgId = requireOrgAdmin(principal);
        return userRepository.findAllByOrganisationId(orgId).stream()
                .map(u -> new StaffSummary(u.getId(), u.getFullName(), u.getEmail(), u.getRole().name(), u.getStatus().name(), u.getCreatedAt()))
                .toList();
    }

    @PostMapping("/staff/invite")
    @Transactional
    public ResponseEntity<StaffSummary> inviteStaff(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @Valid @RequestBody InviteStaffRequest request
    ) {
        UUID orgId = requireOrgAdmin(principal);
        if (entitlementService != null) {
            long currentStaff = userRepository.findAllByOrganisationId(orgId).size();
            entitlementService.checkUserQuota(orgId, currentStaff);
        }
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("A user with this email already exists.");
        }
        Organisation org = organisationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organisation not found."));
        UserRole role = UserRole.valueOf(request.role().trim().toUpperCase(Locale.ROOT));
        if (role == UserRole.PLATFORM_SUPER_ADMIN || role == UserRole.SALES_MANAGER || role == UserRole.SALES_EXECUTIVE || role == UserRole.SUPPORT) {
            throw new IllegalArgumentException("Cannot assign platform-level role inside an organisation.");
        }

        User user = new User(
                org,
                email,
                passwordEncoder.encode(request.temporaryPassword()),
                request.fullName().trim(),
                role
        );
        user.setStatus(UserStatus.ACTIVE);
        User saved = userRepository.save(user);
        auditLogService.record(orgId, principal.userId(), principal.email(), "STAFF_INVITED", "USER", saved.getId().toString(), "Invited " + email + " as " + role);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new StaffSummary(saved.getId(), saved.getFullName(), saved.getEmail(), saved.getRole().name(), saved.getStatus().name(), saved.getCreatedAt()));
    }

    @PatchMapping("/staff/{userId}/status")
    @Transactional
    public StaffSummary updateStaffStatus(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateStaffStatusRequest request
    ) {
        UUID orgId = requireOrgAdmin(principal);
        if (entitlementService != null) {
            entitlementService.requireActiveEntitlement(orgId);
        }
        if (principal.userId().equals(userId)) {
            throw new IllegalArgumentException("You cannot change your own account status.");
        }
        User user = userRepository.findByIdAndOrganisationId(userId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff member not found in your organisation."));
        UserStatus nextStatus = UserStatus.valueOf(request.status().trim().toUpperCase(Locale.ROOT));
        user.setStatus(nextStatus);
        User saved = userRepository.save(user);
        if (nextStatus != UserStatus.ACTIVE && sessionRepository != null) {
            for (UserSession session : sessionRepository.findAllByUserIdOrderByCreatedAtDesc(userId)) {
                if (session.getRevokedAt() == null) {
                    session.revoke();
                    sessionRepository.save(session);
                }
            }
        }
        auditLogService.record(orgId, principal.userId(), principal.email(), "STAFF_STATUS_UPDATED", "USER", userId.toString(), "Status -> " + nextStatus);
        return new StaffSummary(saved.getId(), saved.getFullName(), saved.getEmail(), saved.getRole().name(), saved.getStatus().name(), saved.getCreatedAt());
    }

    @PatchMapping("/staff/{userId}/role")
    @Transactional
    public StaffSummary updateStaffRole(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateStaffRoleRequest request
    ) {
        UUID orgId = requireOrgAdmin(principal);
        if (principal.role() != UserRole.ORG_ADMIN) {
            throw new UnauthorizedException("Only Organisation Administrators can change member roles.");
        }
        if (entitlementService != null) {
            entitlementService.requireActiveEntitlement(orgId);
        }
        if (principal.userId().equals(userId)) {
            throw new IllegalArgumentException("You cannot change your own role.");
        }
        User user = userRepository.findByIdAndOrganisationId(userId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff member not found in your organisation."));
        UserRole nextRole = UserRole.valueOf(request.role().trim().toUpperCase(Locale.ROOT));
        if (nextRole == UserRole.PLATFORM_SUPER_ADMIN || nextRole == UserRole.SALES_MANAGER
                || nextRole == UserRole.SALES_EXECUTIVE || nextRole == UserRole.SUPPORT) {
            throw new IllegalArgumentException("Cannot assign platform-level role inside an organisation.");
        }
        user.setRole(nextRole);
        User saved = userRepository.save(user);
        auditLogService.record(orgId, principal.userId(), principal.email(), "STAFF_ROLE_UPDATED", "USER", userId.toString(), "Role -> " + nextRole);
        return new StaffSummary(saved.getId(), saved.getFullName(), saved.getEmail(), saved.getRole().name(), saved.getStatus().name(), saved.getCreatedAt());
    }

    private UUID requireOrgAdminOrMember(TrackoraPrincipal principal) {
        if (principal == null || principal.organisationId() == null) {
            throw new UnauthorizedException("Organisation context is required.");
        }
        return principal.organisationId();
    }

    private UUID requireOrgAdmin(TrackoraPrincipal principal) {
        UUID orgId = requireOrgAdminOrMember(principal);
        if (principal.role() != UserRole.ORG_ADMIN && principal.role() != UserRole.HR_ADMIN) {
            throw new UnauthorizedException("Organisation Admin privileges are required.");
        }
        return orgId;
    }

    public record UpdateProfileRequest(String name, String industry, String phone, String address) {
    }

    public record InviteStaffRequest(
            @NotBlank String fullName,
            @NotBlank @Email String email,
            @NotBlank String role,
            @NotBlank @Size(min = 12) String temporaryPassword
    ) {
    }

    public record UpdateStaffStatusRequest(@NotBlank String status) {
    }

    public record UpdateStaffRoleRequest(@NotBlank String role) {
    }

    public record StaffSummary(
            UUID id,
            String fullName,
            String email,
            String role,
            String status,
            Instant createdAt
    ) {
    }
}
