package com.mdmtracker.api.common;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import java.util.UUID;

/**
 * A row that belongs to exactly one tenant. The tenant is fixed at creation from
 * the authenticated principal and can never be changed afterwards (the PocketBase
 * rule {@code @request.body.tenant:changed = false}).
 */
@MappedSuperclass
public abstract class TenantOwnedEntity extends BaseEntity {

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    protected TenantOwnedEntity() {
    }

    protected TenantOwnedEntity(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public UUID getTenantId() {
        return tenantId;
    }
}
