package com.mdmtracker.api.user;

import com.mdmtracker.api.security.Role;
import java.util.UUID;

public record MeDto(UUID id, String email, String name, Role role, UUID tenant, String tenantName) {
}
