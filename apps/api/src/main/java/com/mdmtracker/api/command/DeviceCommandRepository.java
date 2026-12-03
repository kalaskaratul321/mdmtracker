package com.mdmtracker.api.command;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceCommandRepository extends JpaRepository<DeviceCommand, UUID> {

    List<DeviceCommand> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);

    Optional<DeviceCommand> findByIdAndTenantId(UUID id, UUID tenantId);

    Optional<DeviceCommand> findByTenantIdAndIdempotencyKey(UUID tenantId, String idempotencyKey);
}
