package com.mdmtracker.api.device;

import com.mdmtracker.api.common.Ownership;
import java.time.Instant;
import java.util.UUID;

public record DeviceDto(UUID id, String name, String model, String platform, String os, Ownership ownership,
                        String assignedUser, String groupName, DeviceStatus status, Instant lastSeen,
                        String policyName, Instant created, Instant updated) {

    static DeviceDto from(Device d) {
        return new DeviceDto(d.getId(), d.getName(), d.getModel(), d.getPlatform(), d.getOs(), d.getOwnership(),
                d.getAssignedUser(), d.getGroupName(), d.getStatus(), d.getLastSeen(), d.getPolicyName(),
                d.getCreatedAt(), d.getUpdatedAt());
    }
}
