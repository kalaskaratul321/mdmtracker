package com.mdmtracker.api.user;

import com.mdmtracker.api.common.TenantOwnedEntity;
import com.mdmtracker.api.security.MdmPrincipal;
import com.mdmtracker.api.security.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(name = "app_user")
public class AppUser extends TenantOwnedEntity {

    @Column(nullable = false)
    private String email;

    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(name = "external_subject")
    private String externalSubject;

    protected AppUser() {
    }

    public AppUser(UUID tenantId, String email, String name, Role role) {
        super(tenantId);
        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.name = name;
        this.role = role;
    }

    void bindSubject(String subject) {
        this.externalSubject = subject;
    }

    void changeRole(Role role) {
        this.role = role;
    }

    public MdmPrincipal toPrincipal() {
        return new MdmPrincipal(getId(), getTenantId(), email, name, role);
    }

    public String getEmail() { return email; }
    public String getName() { return name; }
    public Role getRole() { return role; }
    public String getExternalSubject() { return externalSubject; }
}
