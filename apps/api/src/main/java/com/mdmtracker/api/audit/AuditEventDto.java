package com.mdmtracker.api.audit;

import java.time.Instant;
import java.util.UUID;

public record AuditEventDto(UUID id, String actor, String action, String target, String outcome,
                            String correlation, Instant created) {

    static AuditEventDto from(AuditEvent e) {
        return new AuditEventDto(e.getId(), e.getActor(), e.getAction(), e.getTarget(), e.getOutcome(),
                e.getCorrelationId(), e.getCreatedAt());
    }
}
