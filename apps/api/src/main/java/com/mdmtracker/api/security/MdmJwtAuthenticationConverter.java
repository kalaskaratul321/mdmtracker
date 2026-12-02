package com.mdmtracker.api.security;

import com.mdmtracker.api.user.UserDirectory;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/** Maps a validated OIDC access token to the provisioned tenant user and role. */
@Component
public class MdmJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UserDirectory users;

    public MdmJwtAuthenticationConverter(UserDirectory users) {
        this.users = users;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        return new MdmAuthenticationToken(jwt, users.resolve(jwt).orElse(null));
    }
}
