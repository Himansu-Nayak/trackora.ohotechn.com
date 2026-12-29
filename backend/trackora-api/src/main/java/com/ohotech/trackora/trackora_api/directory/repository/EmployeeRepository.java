package com.ohotech.trackora.trackora_api.directory.repository;

import com.ohotech.trackora.trackora_api.directory.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepository extends JpaRepository<Employee, UUID> {
    List<Employee> findAllByOrganisationIdOrderByFullNameAsc(UUID organisationId);
    Optional<Employee> findByIdAndOrganisationId(UUID id, UUID organisationId);
    long countByOrganisationId(UUID organisationId);
}
