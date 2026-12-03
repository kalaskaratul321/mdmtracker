package com.mdmtracker.api.user;

import com.mdmtracker.api.security.Role;
import jakarta.validation.constraints.NotNull;

public record ChangeRoleRequest(@NotNull Role role) {
}
