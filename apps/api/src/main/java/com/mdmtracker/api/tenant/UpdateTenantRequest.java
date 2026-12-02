package com.mdmtracker.api.tenant;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateTenantRequest(
        @NotBlank @Size(max = 160) String name,
        @Size(max = 100) String region,
        @Min(1) Integer quota) {
}
