package com.mdmtracker.api.policy;

import com.mdmtracker.api.common.Ownership;
import java.time.Instant;
import java.util.UUID;

public record PolicyDto(UUID id, String name, String description, String platform, Ownership ownership,
                        PolicyStatus status, int version, int minOs, boolean requirePassword,
                        boolean disableCamera, UUID sourcePolicyId, Instant publishedAt, Instant created,
                        Instant updated) {

    static PolicyDto from(Policy p) {
        return new PolicyDto(p.getId(), p.getName(), p.getDescription(), p.getPlatform(), p.getOwnership(),
                p.getStatus(), p.getPolicyVersion(), p.getMinOs(), p.isRequirePassword(), p.isDisableCamera(),
                p.getSourcePolicyId(), p.getPublishedAt(), p.getCreatedAt(), p.getUpdatedAt());
    }
}
