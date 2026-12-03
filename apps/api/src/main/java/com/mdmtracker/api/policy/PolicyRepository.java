package com.mdmtracker.api.policy;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PolicyRepository extends JpaRepository<Policy, UUID> {

    List<Policy> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);

    Optional<Policy> findByIdAndTenantId(UUID id, UUID tenantId);
}
