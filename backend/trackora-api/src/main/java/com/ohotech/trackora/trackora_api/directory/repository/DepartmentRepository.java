package com.ohotech.trackora.trackora_api.directory.repository;

import com.ohotech.trackora.trackora_api.directory.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DepartmentRepository extends JpaRepository<Department, UUID> {
    List<Department> findAllByOrganisationIdOrderByNameAsc(UUID organisationId);
    Optional<Department> findByIdAndOrganisationId(UUID id, UUID organisationId);
    long countByOrganisationId(UUID organisationId);
}
