package com.mdmtracker.api.tracker;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrackerItemRepository extends JpaRepository<TrackerItem, UUID> {

    List<TrackerItem> findByTenantIdOrderByKey(UUID tenantId);

    Optional<TrackerItem> findByIdAndTenantId(UUID id, UUID tenantId);
}
