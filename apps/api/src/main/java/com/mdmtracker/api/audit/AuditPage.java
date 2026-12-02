package com.mdmtracker.api.audit;

import java.util.List;

/** Cursor page: pass {@code nextCursor} back as {@code cursor}; null means no more rows. */
public record AuditPage(List<AuditEventDto> items, String nextCursor) {
}
