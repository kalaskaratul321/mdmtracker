package com.mdmtracker.api.user;

import com.mdmtracker.api.security.Role;
import com.mdmtracker.api.tenant.Tenant;
import com.mdmtracker.api.tenant.TenantRepository;
import com.mdmtracker.api.web.MdmProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/** On an empty database, creates the first tenant and owner from {@code mdm.bootstrap.*}. */
@Component
class BootstrapOwner {

    private static final Logger log = LoggerFactory.getLogger(BootstrapOwner.class);

    private final MdmProperties properties;
    private final TenantRepository tenants;
    private final AppUserRepository users;

    BootstrapOwner(MdmProperties properties, TenantRepository tenants, AppUserRepository users) {
        this.properties = properties;
        this.tenants = tenants;
        this.users = users;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void bootstrap() {
        var config = properties.bootstrap();
        if (!StringUtils.hasText(config.ownerEmail()) || tenants.count() > 0) {
            return;
        }
        String tenantName = StringUtils.hasText(config.tenantName()) ? config.tenantName() : "Default organization";
        Tenant tenant = tenants.save(new Tenant(tenantName));
        users.save(new AppUser(tenant.getId(), config.ownerEmail(), config.ownerName(), Role.OWNER));
        log.info("Bootstrapped tenant '{}' with owner {}", tenantName, config.ownerEmail());
    }
}
