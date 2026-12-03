package com.mdmtracker.api.tracker;

import com.mdmtracker.api.audit.AuditService;
import com.mdmtracker.api.common.NotFoundException;
import com.mdmtracker.api.security.MdmPrincipal;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TrackerService {

    private final TrackerItemRepository items;
    private final AuditService audit;

    public TrackerService(TrackerItemRepository items, AuditService audit) {
        this.items = items;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<TrackerItemDto> list(MdmPrincipal me) {
        return items.findByTenantIdOrderByKey(me.tenantId()).stream().map(TrackerItemDto::from).toList();
    }

    @Transactional
    public TrackerItemDto create(MdmPrincipal me, TrackerItemRequest request) {
        TrackerItem item = items.saveAndFlush(new TrackerItem(me.tenantId(), request.key(), request.status()));
        audit.record(me, "Tracker item created", item.getKey(), item.getId());
        return TrackerItemDto.from(item);
    }

    @Transactional
    public TrackerItemDto update(MdmPrincipal me, UUID id, TrackerItemRequest request) {
        TrackerItem item = items.findByIdAndTenantId(id, me.tenantId())
                .orElseThrow(() -> new NotFoundException("Tracker item"));
        item.update(request.key(), request.status());
        audit.record(me, "Tracker item updated", item.getKey(), item.getId());
        return TrackerItemDto.from(items.saveAndFlush(item));
    }
}
