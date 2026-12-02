package com.mdmtracker.api.device;

import com.mdmtracker.api.common.Ownership;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Body for registering or editing a device. Tenant and status are never accepted from the client. */
public record DeviceDetails(
        @NotBlank @Size(max = 160) String name,
        @NotBlank @Size(max = 160) String model,
        @NotBlank @Size(max = 30) String os,
        @NotNull Ownership ownership,
        @Size(max = 160) String assignedUser,
        @Size(max = 100) String groupName) {
}
