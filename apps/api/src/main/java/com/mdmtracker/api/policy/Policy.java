package com.mdmtracker.api.policy;

import com.mdmtracker.api.common.BusinessRuleException;
import com.mdmtracker.api.common.Ownership;
import com.mdmtracker.api.common.TenantOwnedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * A versioned policy. Drafts can be edited; once published a version is immutable and
 * changes go into a new draft created from it (the "New version" action).
 */
@Entity
@Table(name = "policy")
public class Policy extends TenantOwnedEntity {

    private String name;
    private String description;
    private String platform = "Android Enterprise";

    @Enumerated(EnumType.STRING)
    private Ownership ownership;

    @Enumerated(EnumType.STRING)
    private PolicyStatus status = PolicyStatus.DRAFT;

    @Column(name = "policy_version", nullable = false, updatable = false)
    private int policyVersion;

    @Column(name = "min_os")
    private int minOs;

    @Column(name = "require_password")
    private boolean requirePassword;

    @Column(name = "disable_camera")
    private boolean disableCamera;

    @Column(name = "source_policy_id", updatable = false)
    private UUID sourcePolicyId;

    @Column(name = "published_at")
    private Instant publishedAt;

    protected Policy() {
    }

    private Policy(UUID tenantId, int policyVersion, UUID sourcePolicyId) {
        super(tenantId);
        this.policyVersion = policyVersion;
        this.sourcePolicyId = sourcePolicyId;
    }

    public static Policy newDraft(UUID tenantId, PolicyDetails details) {
        Policy p = new Policy(tenantId, 1, null);
        p.apply(details);
        return p;
    }

    public static Policy nextVersionOf(Policy source, PolicyDetails details) {
        Policy p = new Policy(source.getTenantId(), source.policyVersion + 1, source.getId());
        p.apply(details);
        return p;
    }

    public void edit(PolicyDetails details) {
        requireDraft();
        apply(details);
    }

    public void publish() {
        requireDraft();
        this.status = PolicyStatus.PUBLISHED;
        this.publishedAt = Instant.now();
    }

    private void requireDraft() {
        if (status == PolicyStatus.PUBLISHED) {
            throw new BusinessRuleException("POLICY_IMMUTABLE",
                    "Published policies are immutable. Create a new version.");
        }
    }

    private void apply(PolicyDetails d) {
        this.name = d.name().trim();
        this.description = d.description();
        this.ownership = d.ownership();
        this.minOs = d.minOs();
        this.requirePassword = d.requirePassword();
        this.disableCamera = d.disableCamera();
    }

    public String label() {
        return name + " · v" + policyVersion;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getPlatform() { return platform; }
    public Ownership getOwnership() { return ownership; }
    public PolicyStatus getStatus() { return status; }
    public int getPolicyVersion() { return policyVersion; }
    public int getMinOs() { return minOs; }
    public boolean isRequirePassword() { return requirePassword; }
    public boolean isDisableCamera() { return disableCamera; }
    public UUID getSourcePolicyId() { return sourcePolicyId; }
    public Instant getPublishedAt() { return publishedAt; }
}
