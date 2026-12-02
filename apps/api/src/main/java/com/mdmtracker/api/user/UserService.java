package com.mdmtracker.api.user;

import com.mdmtracker.api.audit.AuditService;
import com.mdmtracker.api.common.BusinessRuleException;
import com.mdmtracker.api.common.NotFoundException;
import com.mdmtracker.api.security.MdmPrincipal;
import com.mdmtracker.api.security.Role;
import com.mdmtracker.api.tenant.TenantRepository;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final AppUserRepository users;
    private final TenantRepository tenants;
    private final AuditService audit;

    public UserService(AppUserRepository users, TenantRepository tenants, AuditService audit) {
        this.users = users;
        this.tenants = tenants;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public MeDto me(MdmPrincipal me) {
        String tenantName = tenants.findById(me.tenantId()).map(t -> t.getName()).orElse(null);
        return new MeDto(me.userId(), me.email(), me.name(), me.role(), me.tenantId(), tenantName);
    }

    @Transactional(readOnly = true)
    public List<UserDto> list(MdmPrincipal me) {
        return users.findByTenantIdOrderByEmail(me.tenantId()).stream().map(UserDto::from).toList();
    }

    /** Administrator provisioning replaces public signup. Only an owner can create another owner. */
    @Transactional
    public UserDto create(MdmPrincipal me, CreateUserRequest request) {
        if (request.role() == Role.OWNER && me.role() != Role.OWNER) {
            throw new AccessDeniedException("Only a tenant owner can grant the owner role.");
        }
        if (users.findByEmail(request.email().trim()).isPresent()) {
            throw new BusinessRuleException("USER_EXISTS", "A user with this email already exists.");
        }
        AppUser user = users.save(new AppUser(me.tenantId(), request.email(), request.name(), request.role()));
        audit.record(me, "User provisioned", user.getEmail() + " · " + user.getRole().value(), user.getId());
        return UserDto.from(user);
    }

    @Transactional
    public UserDto changeRole(MdmPrincipal me, java.util.UUID id, Role role) {
        if (me.userId().equals(id)) {
            throw new BusinessRuleException("SELF_ROLE_CHANGE", "You cannot change your own role.");
        }
        AppUser user = users.findByIdAndTenantId(id, me.tenantId()).orElseThrow(() -> new NotFoundException("User"));
        user.changeRole(role);
        audit.record(me, "User role changed", user.getEmail() + " · " + role.value(), user.getId());
        return UserDto.from(user);
    }
}
