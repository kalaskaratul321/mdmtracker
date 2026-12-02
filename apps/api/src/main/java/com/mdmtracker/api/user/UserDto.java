package com.mdmtracker.api.user;

import com.mdmtracker.api.security.Role;
import java.util.UUID;

public record UserDto(UUID id, String email, String name, Role role, UUID tenant) {

    static UserDto from(AppUser u) {
        return new UserDto(u.getId(), u.getEmail(), u.getName(), u.getRole(), u.getTenantId());
    }
}
