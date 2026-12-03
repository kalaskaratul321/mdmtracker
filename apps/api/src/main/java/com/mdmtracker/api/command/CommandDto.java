package com.mdmtracker.api.command;

import java.time.Instant;
import java.util.UUID;

public record CommandDto(UUID id, CommandAction action, UUID deviceId, String deviceName, String reason,
                         CommandState state, boolean requiresApproval, UUID requestedBy, UUID approvedBy,
                         Instant approvedAt, Instant created, Instant updated) {

    static CommandDto from(DeviceCommand c) {
        return new CommandDto(c.getId(), c.getAction(), c.getDeviceId(), c.getDeviceName(), c.getReason(),
                c.getState(), c.getAction().requiresApproval(), c.getRequestedBy(), c.getApprovedBy(),
                c.getApprovedAt(), c.getCreatedAt(), c.getUpdatedAt());
    }
}
