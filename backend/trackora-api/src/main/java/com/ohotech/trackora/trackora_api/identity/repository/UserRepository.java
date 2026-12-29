package com.ohotech.trackora.trackora_api.identity.repository;

import com.ohotech.trackora.trackora_api.identity.entity.User;
import com.ohotech.trackora.trackora_api.identity.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<User> findAllByOrganisationId(UUID organisationId);

    List<User> findAllByRole(UserRole role);

    Optional<User> findByIdAndOrganisationId(UUID id, UUID organisationId);
}
