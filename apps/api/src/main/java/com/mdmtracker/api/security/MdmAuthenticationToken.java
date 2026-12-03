package com.mdmtracker.api.security;

import java.util.List;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Authenticated by a valid JWT. {@link #getPrincipal()} is {@code null} when the
 * identity is not provisioned in any tenant: such a caller has no authorities and
 * every tenant endpoint answers 403 (closed signup).
 */
public class MdmAuthenticationToken extends AbstractAuthenticationToken {

    private final Jwt jwt;
    private final MdmPrincipal principal;

    public MdmAuthenticationToken(Jwt jwt, MdmPrincipal principal) {
        super(principal == null ? List.of() : List.of(new SimpleGrantedAuthority(principal.role().authority())));
        this.jwt = jwt;
        this.principal = principal;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return jwt;
    }

    @Override
    public MdmPrincipal getPrincipal() {
        return principal;
    }

    @Override
    public String getName() {
        return principal != null ? principal.email() : jwt.getSubject();
    }
}
