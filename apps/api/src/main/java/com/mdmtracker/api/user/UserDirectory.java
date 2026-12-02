package com.mdmtracker.api.user;

import com.mdmtracker.api.security.MdmPrincipal;
import java.util.Optional;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Resolves an OIDC identity to a provisioned user. Signup is closed: an identity is
 * accepted only if an administrator created a user with that email. The first sign-in
 * binds the token subject to the user, and only when the IdP says the email is verified.
 */
@Service
public class UserDirectory {

    private final AppUserRepository users;

    public UserDirectory(AppUserRepository users) {
        this.users = users;
    }

    @Transactional
    public Optional<MdmPrincipal> resolve(Jwt jwt) {
        Optional<AppUser> bound = users.findByExternalSubject(jwt.getSubject());
        if (bound.isPresent()) {
            return bound.map(AppUser::toPrincipal);
        }
        String email = jwt.getClaimAsString("email");
        if (email == null || !Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified"))) {
            return Optional.empty();
        }
        return users.findByEmail(email)
                .filter(u -> u.getExternalSubject() == null)
                .map(u -> {
                    u.bindSubject(jwt.getSubject());
                    return u.toPrincipal();
                });
    }
}
