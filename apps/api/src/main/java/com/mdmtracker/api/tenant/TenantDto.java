package com.mdmtracker.api.tenant;

import java.util.UUID;

public record TenantDto(UUID id, String name, String region, Integer quota) {

    static TenantDto from(Tenant t) {
        return new TenantDto(t.getId(), t.getName(), t.getRegion(), t.getQuota());
    }
}
