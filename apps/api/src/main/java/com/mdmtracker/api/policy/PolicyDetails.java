package com.mdmtracker.api.policy;

import com.mdmtracker.api.common.Ownership;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PolicyDetails(
        @NotBlank @Size(max = 160) String name,
        @Size(max = 1500) String description,
        @NotNull Ownership ownership,
        @Min(10) @Max(30) int minOs,
        boolean requirePassword,
        boolean disableCamera) {
}
