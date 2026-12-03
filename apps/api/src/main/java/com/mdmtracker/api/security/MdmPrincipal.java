package com.mdmtracker.api.security;

import java.util.UUID;

/**
 * The provisioned user behind a validated access token. The tenant comes from our
 * own user directory, never from the browser or a client-editable token claim.
 */
public record MdmPrincipal(UUID userId, UUID tenantId, String email, String name, Role role) {

    public boolean canManage() {
        return role == Role.OWNER || role == Role.ADMIN;
    }
}
