package com.mdmtracker.api.device;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Every finder is tenant-scoped; callers never look a device up by id alone. */
public interface DeviceRepository extends JpaRepository<Device, UUID> {

    List<Device> findByTenantIdOrderByName(UUID tenantId);

    Optional<Device> findByIdAndTenantId(UUID id, UUID tenantId);
}
