package com.mdmtracker.api.command;

import com.mdmtracker.api.security.MdmPrincipal;
import com.mdmtracker.api.security.Roles;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/v1/commands")
@Tag(name = "Commands")
public class CommandController {

    private final CommandService commands;

    public CommandController(CommandService commands) {
        this.commands = commands;
    }

    @GetMapping
    @PreAuthorize(Roles.READ)
    @Operation(operationId = "listCommands", summary = "Newest first")
    public List<CommandDto> list(@AuthenticationPrincipal MdmPrincipal me) {
        return commands.list(me);
    }

    @PostMapping
    @PreAuthorize(Roles.MANAGE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(operationId = "requestCommand",
            summary = "Request a command; high-risk actions start as 'Awaiting approval'")
    public CommandDto request(@AuthenticationPrincipal MdmPrincipal me,
                              @RequestHeader(name = "Idempotency-Key", required = false) @Size(max = 100) String key,
                              @Valid @RequestBody RequestCommandRequest body) {
        return commands.request(me, body, key);
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize(Roles.MANAGE)
    @Operation(operationId = "approveCommand", summary = "Approve a command awaiting approval; it becomes 'Queued'")
    public CommandDto approve(@AuthenticationPrincipal MdmPrincipal me, @PathVariable UUID id) {
        return commands.approve(me, id);
    }
}
