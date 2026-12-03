package com.mdmtracker.api.audit;

import com.mdmtracker.api.security.MdmPrincipal;
import com.mdmtracker.api.web.CorrelationIdFilter;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {

    public static final int MAX_PAGE = 200;
    static final int MAX_EXPORT = 50_000;

    private final AuditEventRepository events;

    public AuditService(AuditEventRepository events) {
        this.events = events;
    }

    /**
     * Records an audit event in the caller's transaction (replaces the PocketBase
     * {@code mdm-audit.pb.js} hook). MANDATORY propagation means a change and its audit
     * event commit or roll back together.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void record(MdmPrincipal actor, String action, String target, UUID targetId) {
        events.save(new AuditEvent(actor.tenantId(), actor.email(), action, target, targetId, "Success",
                CorrelationIdFilter.current()));
    }

    @Transactional(readOnly = true)
    public AuditPage list(MdmPrincipal me, String query, String cursor, int limit) {
        int size = Math.clamp(limit, 1, MAX_PAGE);
        String q = normalize(query);
        List<AuditEvent> rows;
        if (cursor == null || cursor.isBlank()) {
            rows = events.firstPage(me.tenantId(), q, Limit.of(size + 1));
        } else {
            Cursor c = Cursor.decode(cursor);
            rows = events.pageBefore(me.tenantId(), q, c.createdAt(), c.id(), Limit.of(size + 1));
        }
        String next = null;
        if (rows.size() > size) {
            rows = new ArrayList<>(rows.subList(0, size));
            AuditEvent last = rows.getLast();
            next = new Cursor(last.getCreatedAt(), last.getId()).encode();
        }
        return new AuditPage(rows.stream().map(AuditEventDto::from).toList(), next);
    }

    /** Export is itself an audited action. */
    @Transactional
    public List<AuditEventDto> export(MdmPrincipal me, String query) {
        List<AuditEventDto> rows = events.firstPage(me.tenantId(), normalize(query), Limit.of(MAX_EXPORT))
                .stream().map(AuditEventDto::from).toList();
        record(me, "Audit exported", rows.size() + " events", null);
        return rows;
    }

    private static String normalize(String query) {
        return query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
    }

    record Cursor(Instant createdAt, UUID id) {

        String encode() {
            String raw = createdAt.toString() + "|" + id;
            return Base64.getUrlEncoder().withoutPadding().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
        }

        static Cursor decode(String value) {
            String raw = new String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8);
            int bar = raw.indexOf('|');
            if (bar < 0) {
                throw new IllegalArgumentException("Invalid cursor");
            }
            return new Cursor(Instant.parse(raw.substring(0, bar)), UUID.fromString(raw.substring(bar + 1)));
        }
    }
}
