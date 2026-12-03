package com.mdmtracker.api.tenant;

import com.mdmtracker.api.security.MdmPrincipal;
import com.mdmtracker.api.security.Roles;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tenant")
@Tag(name = "Tenant")
public class TenantController {

    private final TenantService tenants;

    public TenantController(TenantService tenants) {
        this.tenants = tenants;
    }

    @GetMapping
    @PreAuthorize(Roles.MEMBER)
    @Operation(operationId = "getTenant", summary = "The caller's own tenant")
    public TenantDto get(@AuthenticationPrincipal MdmPrincipal me) {
        return tenants.current(me);
    }

    @PutMapping
    @PreAuthorize(Roles.OWNER)
    @Operation(operationId = "updateTenant", summary = "Update tenant settings (owner only)")
    public TenantDto update(@AuthenticationPrincipal MdmPrincipal me, @Valid @RequestBody UpdateTenantRequest request) {
        return tenants.update(me, request);
    }
}
