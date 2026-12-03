package com.mdmtracker.api.tracker;

import java.time.Instant;
import java.util.UUID;

public record TrackerItemDto(UUID id, String key, TrackerStatus status, Instant created, Instant updated) {

    static TrackerItemDto from(TrackerItem t) {
        return new TrackerItemDto(t.getId(), t.getKey(), t.getStatus(), t.getCreatedAt(), t.getUpdatedAt());
    }
}
