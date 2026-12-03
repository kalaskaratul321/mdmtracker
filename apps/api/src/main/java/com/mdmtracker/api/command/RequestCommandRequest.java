package com.mdmtracker.api.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record RequestCommandRequest(
        @NotNull UUID deviceId,
        @NotNull CommandAction action,
        @NotBlank @Size(max = 1500) String reason) {
}
