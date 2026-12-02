package com.mdmtracker.api.policy;

import com.mdmtracker.api.security.MdmPrincipal;
import com.mdmtracker.api.security.Roles;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/policies")
@Tag(name = "Policies")
public class PolicyController {

    private final PolicyService policies;

    public PolicyController(PolicyService policies) {
        this.policies = policies;
    }

    @GetMapping
    @PreAuthorize(Roles.READ)
    @Operation(operationId = "listPolicies", summary = "Newest first")
    public List<PolicyDto> list(@AuthenticationPrincipal MdmPrincipal me) {
        return policies.list(me);
    }

    @GetMapping("/{id}")
    @PreAuthorize(Roles.READ)
    @Operation(operationId = "getPolicy")
    public PolicyDto get(@AuthenticationPrincipal MdmPrincipal me, @PathVariable UUID id) {
        return policies.get(me, id);
    }

    @PostMapping
    @PreAuthorize(Roles.MANAGE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(operationId = "createPolicyDraft", summary = "Create a draft, or the next version of a policy")
    public PolicyDto create(@AuthenticationPrincipal MdmPrincipal me, @Valid @RequestBody CreatePolicyRequest body) {
        return policies.create(me, body);
    }

    @PutMapping("/{id}")
    @PreAuthorize(Roles.MANAGE)
    @Operation(operationId = "updatePolicyDraft", summary = "Edit a draft; 409 POLICY_IMMUTABLE once published")
    public PolicyDto update(@AuthenticationPrincipal MdmPrincipal me, @PathVariable UUID id,
                            @Valid @RequestBody PolicyDetails body) {
        return policies.update(me, id, body);
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize(Roles.MANAGE)
    @Operation(operationId = "publishPolicy", summary = "Publish a draft; the version becomes immutable")
    public PolicyDto publish(@AuthenticationPrincipal MdmPrincipal me, @PathVariable UUID id) {
        return policies.publish(me, id);
    }
}
