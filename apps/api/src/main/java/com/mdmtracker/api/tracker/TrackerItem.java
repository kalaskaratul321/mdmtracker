package com.mdmtracker.api.tracker;

import com.mdmtracker.api.common.TenantOwnedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.util.UUID;

/** Delivery-tracker item (backlog / RAID key and its status), ported from mdm_tracker. */
@Entity
@Table(name = "tracker_item")
public class TrackerItem extends TenantOwnedEntity {

    @Column(name = "item_key", nullable = false)
    private String key;

    @Enumerated(EnumType.STRING)
    private TrackerStatus status;

    protected TrackerItem() {
    }

    public TrackerItem(UUID tenantId, String key, TrackerStatus status) {
        super(tenantId);
        update(key, status);
    }

    public void update(String key, TrackerStatus status) {
        this.key = key.trim();
        this.status = status;
    }

    public String getKey() { return key; }
    public TrackerStatus getStatus() { return status; }
}
