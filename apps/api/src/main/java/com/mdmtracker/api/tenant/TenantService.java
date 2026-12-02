package com.mdmtracker.api.tenant;

import com.mdmtracker.api.audit.AuditService;
import com.mdmtracker.api.common.NotFoundException;
import com.mdmtracker.api.security.MdmPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TenantService {

    private final TenantRepository tenants;
    private final AuditService audit;

    public TenantService(TenantRepository tenants, AuditService audit) {
        this.tenants = tenants;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public TenantDto current(MdmPrincipal me) {
        return TenantDto.from(load(me));
    }

    @Transactional
    public TenantDto update(MdmPrincipal me, UpdateTenantRequest request) {
        Tenant tenant = load(me);
        tenant.updateSettings(request.name().trim(), request.region(), request.quota());
        audit.record(me, "Updated tenant settings", tenant.getName(), tenant.getId());
        return TenantDto.from(tenant);
    }

    private Tenant load(MdmPrincipal me) {
        return tenants.findById(me.tenantId()).orElseThrow(() -> new NotFoundException("Tenant"));
    }
}
