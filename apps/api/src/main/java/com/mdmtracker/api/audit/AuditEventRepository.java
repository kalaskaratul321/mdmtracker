package com.mdmtracker.api.audit;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/** Deliberately exposes no update or delete operations. */
public interface AuditEventRepository extends Repository<AuditEvent, UUID> {

    AuditEvent save(AuditEvent event);

    String MATCH = """
            (:q = '' or lower(concat(e.actor, ' ', e.action, ' ', coalesce(e.target, ''), ' ', e.outcome))
                like concat('%', :q, '%'))
            """;

    @Query("select e from AuditEvent e where e.tenantId = :tenantId and " + MATCH
            + " order by e.createdAt desc, e.id desc")
    List<AuditEvent> firstPage(@Param("tenantId") UUID tenantId, @Param("q") String q, Limit limit);

    @Query("select e from AuditEvent e where e.tenantId = :tenantId and " + MATCH
            + " and (e.createdAt < :before or (e.createdAt = :before and e.id < :beforeId))"
            + " order by e.createdAt desc, e.id desc")
    List<AuditEvent> pageBefore(@Param("tenantId") UUID tenantId, @Param("q") String q,
                                @Param("before") Instant before, @Param("beforeId") UUID beforeId, Limit limit);
}
