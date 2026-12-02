package com.mdmtracker.api.user;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {

    Optional<AppUser> findByExternalSubject(String externalSubject);

    @Query("select u from AppUser u where lower(u.email) = lower(?1)")
    Optional<AppUser> findByEmail(String email);

    List<AppUser> findByTenantIdOrderByEmail(UUID tenantId);

    Optional<AppUser> findByIdAndTenantId(UUID id, UUID tenantId);
}
