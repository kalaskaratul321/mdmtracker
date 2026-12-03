package com.mdmtracker.api.web;

import org.springframework.security.access.AccessDeniedException;

/** The token is valid but the identity has not been provisioned in a tenant. */
public class NotProvisionedException extends AccessDeniedException {

    public NotProvisionedException() {
        super("Your account has not been added to an organization. Ask your administrator for access.");
    }
}
