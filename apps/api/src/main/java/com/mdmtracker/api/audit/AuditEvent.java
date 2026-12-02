package com.mdmtracker.api.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.Immutable;

/** Append-only. The table also rejects UPDATE/DELETE with a trigger. */
@Entity
@Immutable
@Table(name = "audit_event")
public class AuditEvent {

    @Id
    private UUID id = UUID.randomUUID();

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private UUID tenantId;

    private String actor;
    private String action;
    private String target;

    @Column(name = "target_id")
    private UUID targetId;

    private String outcome;

    @Column(name = "correlation_id")
    private String correlationId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected AuditEvent() {
    }

    AuditEvent(UUID tenantId, String actor, String action, String target, UUID targetId, String outcome,
               String correlationId) {
        this.tenantId = tenantId;
        this.actor = actor;
        this.action = action;
        this.target = target;
        this.targetId = targetId;
        this.outcome = outcome;
        this.correlationId = correlationId;
    }

    public UUID getId() { return id; }
    public UUID getTenantId() { return tenantId; }
    public String getActor() { return actor; }
    public String getAction() { return action; }
    public String getTarget() { return target; }
    public UUID getTargetId() { return targetId; }
    public String getOutcome() { return outcome; }
    public String getCorrelationId() { return correlationId; }
    public Instant getCreatedAt() { return createdAt; }
}
