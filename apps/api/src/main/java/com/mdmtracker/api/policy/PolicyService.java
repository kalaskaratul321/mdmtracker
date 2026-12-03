package com.mdmtracker.api.policy;

import com.mdmtracker.api.audit.AuditService;
import com.mdmtracker.api.common.NotFoundException;
import com.mdmtracker.api.security.MdmPrincipal;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PolicyService {

    private final PolicyRepository policies;
    private final AuditService audit;

    public PolicyService(PolicyRepository policies, AuditService audit) {
        this.policies = policies;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<PolicyDto> list(MdmPrincipal me) {
        return policies.findByTenantIdOrderByCreatedAtDesc(me.tenantId()).stream().map(PolicyDto::from).toList();
    }

    @Transactional(readOnly = true)
    public PolicyDto get(MdmPrincipal me, UUID id) {
        return PolicyDto.from(load(me, id));
    }

    @Transactional
    public PolicyDto create(MdmPrincipal me, CreatePolicyRequest request) {
        Policy draft = request.sourcePolicyId() == null
                ? Policy.newDraft(me.tenantId(), request.details())
                : Policy.nextVersionOf(load(me, request.sourcePolicyId()), request.details());
        draft = policies.saveAndFlush(draft);
        audit.record(me, "Policy draft created", draft.label(), draft.getId());
        return PolicyDto.from(draft);
    }

    @Transactional
    public PolicyDto update(MdmPrincipal me, UUID id, PolicyDetails details) {
        Policy policy = load(me, id);
        policy.edit(details);
        audit.record(me, "Policy draft updated", policy.label(), policy.getId());
        return PolicyDto.from(policies.saveAndFlush(policy));
    }

    @Transactional
    public PolicyDto publish(MdmPrincipal me, UUID id) {
        Policy policy = load(me, id);
        policy.publish();
        audit.record(me, "Policy version published", policy.label(), policy.getId());
        return PolicyDto.from(policies.saveAndFlush(policy));
    }

    private Policy load(MdmPrincipal me, UUID id) {
        return policies.findByIdAndTenantId(id, me.tenantId()).orElseThrow(() -> new NotFoundException("Policy"));
    }
}
