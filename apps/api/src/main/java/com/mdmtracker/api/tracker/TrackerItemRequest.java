package com.mdmtracker.api.tracker;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TrackerItemRequest(@NotBlank @Size(max = 60) String key, @NotNull TrackerStatus status) {
}
