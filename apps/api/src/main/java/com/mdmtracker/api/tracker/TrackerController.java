package com.mdmtracker.api.tracker;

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
@RequestMapping("/api/v1/tracker")
@Tag(name = "Tracker")
public class TrackerController {

    private final TrackerService tracker;

    public TrackerController(TrackerService tracker) {
        this.tracker = tracker;
    }

    @GetMapping
    @PreAuthorize(Roles.READ)
    @Operation(operationId = "listTrackerItems")
    public List<TrackerItemDto> list(@AuthenticationPrincipal MdmPrincipal me) {
        return tracker.list(me);
    }

    @PostMapping
    @PreAuthorize(Roles.MANAGE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(operationId = "createTrackerItem")
    public TrackerItemDto create(@AuthenticationPrincipal MdmPrincipal me, @Valid @RequestBody TrackerItemRequest body) {
        return tracker.create(me, body);
    }

    @PutMapping("/{id}")
    @PreAuthorize(Roles.MANAGE)
    @Operation(operationId = "updateTrackerItem")
    public TrackerItemDto update(@AuthenticationPrincipal MdmPrincipal me, @PathVariable UUID id,
                                 @Valid @RequestBody TrackerItemRequest body) {
        return tracker.update(me, id, body);
    }
}
