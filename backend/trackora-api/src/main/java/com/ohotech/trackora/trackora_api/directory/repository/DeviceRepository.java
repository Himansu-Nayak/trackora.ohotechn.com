package com.ohotech.trackora.trackora_api.directory.repository;

import com.ohotech.trackora.trackora_api.directory.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DeviceRepository extends JpaRepository<Device, UUID> {
    List<Device> findAllByOrganisationIdOrderByDeviceNameAsc(UUID organisationId);
    Optional<Device> findByIdAndOrganisationId(UUID id, UUID organisationId);
    long countByOrganisationId(UUID organisationId);
}
