package com.mdmtracker.api.security;

/**
 * SpEL expressions for {@code @PreAuthorize}, mirroring the PocketBase collection rules:
 * <ul>
 *   <li>{@link #READ}: every management role may read tenant data (employees may not).</li>
 *   <li>{@link #MANAGE}: only owners and admins may create or change records.</li>
 *   <li>{@link #OWNER}: tenant settings are owner-only.</li>
 * </ul>
 */
public final class Roles {

    public static final String READ = "hasAnyRole('OWNER','ADMIN','SECURITY','HELPDESK','AUDITOR')";
    public static final String MANAGE = "hasAnyRole('OWNER','ADMIN')";
    public static final String OWNER = "hasRole('OWNER')";
    public static final String MEMBER = "hasAnyRole('OWNER','ADMIN','SECURITY','HELPDESK','AUDITOR','EMPLOYEE')";

    private Roles() {
    }
}
