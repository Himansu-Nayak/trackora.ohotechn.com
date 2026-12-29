package com.ohotech.trackora.trackora_api.directory.controller;

import com.ohotech.trackora.trackora_api.billing.service.SubscriptionEntitlementService;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import com.ohotech.trackora.trackora_api.directory.entity.Department;
import com.ohotech.trackora.trackora_api.directory.entity.Device;
import com.ohotech.trackora.trackora_api.directory.entity.Employee;
import com.ohotech.trackora.trackora_api.directory.repository.DepartmentRepository;
import com.ohotech.trackora.trackora_api.directory.repository.DeviceRepository;
import com.ohotech.trackora.trackora_api.directory.repository.EmployeeRepository;
import com.ohotech.trackora.trackora_api.security.TrackoraPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/directory")
public class DirectoryController {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final DeviceRepository deviceRepository;
    private final SubscriptionEntitlementService entitlementService;

    public DirectoryController(
            DepartmentRepository departmentRepository,
            EmployeeRepository employeeRepository,
            DeviceRepository deviceRepository
    ) {
        this(departmentRepository, employeeRepository, deviceRepository, null);
    }

    @Autowired
    public DirectoryController(
            DepartmentRepository departmentRepository,
            EmployeeRepository employeeRepository,
            DeviceRepository deviceRepository,
            SubscriptionEntitlementService entitlementService
    ) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
        this.deviceRepository = deviceRepository;
        this.entitlementService = entitlementService;
    }

    @GetMapping("/departments")
    public List<Department> listDepartments(@AuthenticationPrincipal TrackoraPrincipal principal) {
        return departmentRepository.findAllByOrganisationIdOrderByNameAsc(requireReadEntitledOrgId(principal));
    }

    @PostMapping("/departments")
    public ResponseEntity<Department> createDepartment(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @Valid @RequestBody CreateDepartmentRequest request
    ) {
        UUID orgId = requireOrgId(principal);
        if (entitlementService != null) {
            entitlementService.requireActiveEntitlement(orgId);
        }
        Department saved = departmentRepository.save(
                new Department(orgId, request.name().trim(), request.code().trim().toUpperCase())
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/employees")
    public List<Employee> listEmployees(@AuthenticationPrincipal TrackoraPrincipal principal) {
        return employeeRepository.findAllByOrganisationIdOrderByFullNameAsc(requireReadEntitledOrgId(principal));
    }

    @PostMapping("/employees")
    public ResponseEntity<Employee> createEmployee(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @Valid @RequestBody CreateEmployeeRequest request
    ) {
        UUID orgId = requireOrgId(principal);
        if (entitlementService != null) {
            entitlementService.checkUserQuota(orgId, employeeRepository.countByOrganisationId(orgId));
        }
        Employee saved = employeeRepository.save(
                new Employee(
                        orgId,
                        request.departmentId(),
                        request.employeeCode().trim().toUpperCase(),
                        request.fullName().trim(),
                        request.email().trim().toLowerCase(),
                        request.jobTitle().trim()
                )
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/devices")
    public List<Device> listDevices(@AuthenticationPrincipal TrackoraPrincipal principal) {
        return deviceRepository.findAllByOrganisationIdOrderByDeviceNameAsc(requireReadEntitledOrgId(principal));
    }

    @PostMapping("/devices")
    public ResponseEntity<Device> createDevice(
            @AuthenticationPrincipal TrackoraPrincipal principal,
            @Valid @RequestBody CreateDeviceRequest request
    ) {
        UUID orgId = requireOrgId(principal);
        if (entitlementService != null) {
            entitlementService.checkDeviceQuota(orgId, deviceRepository.countByOrganisationId(orgId));
        }
        Device saved = deviceRepository.save(
                new Device(
                        orgId,
                        request.employeeId(),
                        request.deviceName().trim(),
                        request.osName().trim(),
                        request.agentVersion().trim()
                )
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    private UUID requireReadEntitledOrgId(TrackoraPrincipal principal) {
        UUID orgId = requireOrgId(principal);
        if (entitlementService != null) {
            entitlementService.requireReadEntitlement(orgId);
        }
        return orgId;
    }

    private UUID requireOrgId(TrackoraPrincipal principal) {
        if (principal == null || principal.organisationId() == null) {
            throw new UnauthorizedException("Organisation context is required.");
        }
        return principal.organisationId();
    }

    public record CreateDepartmentRequest(
            @NotBlank(message = "Department name is required.") String name,
            @NotBlank(message = "Department code is required.") String code
    ) {
    }

    public record CreateEmployeeRequest(
            UUID departmentId,
            @NotBlank(message = "Employee code is required.") String employeeCode,
            @NotBlank(message = "Full name is required.") String fullName,
            @NotBlank(message = "Work email is required.") @Email String email,
            @NotBlank(message = "Job title is required.") String jobTitle
    ) {
    }

    public record CreateDeviceRequest(
            UUID employeeId,
            @NotBlank(message = "Device name is required.") String deviceName,
            @NotBlank(message = "Operating system is required.") String osName,
            @NotBlank(message = "Agent version is required.") String agentVersion
    ) {
    }
}
