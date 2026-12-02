package com.mdmtracker.api.command;

import com.mdmtracker.api.audit.AuditService;
import com.mdmtracker.api.common.NotFoundException;
import com.mdmtracker.api.device.Device;
import com.mdmtracker.api.device.DeviceService;
import com.mdmtracker.api.security.MdmPrincipal;
import com.mdmtracker.api.web.MdmProperties;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommandService {

    private final DeviceCommandRepository commands;
    private final DeviceService devices;
    private final AuditService audit;
    private final MdmProperties properties;

    public CommandService(DeviceCommandRepository commands, DeviceService devices, AuditService audit,
                          MdmProperties properties) {
        this.commands = commands;
        this.devices = devices;
        this.audit = audit;
        this.properties = properties;
    }

    @Transactional(readOnly = true)
    public List<CommandDto> list(MdmPrincipal me) {
        return commands.findByTenantIdOrderByCreatedAtDesc(me.tenantId()).stream().map(CommandDto::from).toList();
    }

    /** A repeated Idempotency-Key returns the original command instead of creating a second one. */
    @Transactional
    public CommandDto request(MdmPrincipal me, RequestCommandRequest request, String idempotencyKey) {
        if (idempotencyKey != null) {
            Optional<DeviceCommand> existing = commands.findByTenantIdAndIdempotencyKey(me.tenantId(), idempotencyKey);
            if (existing.isPresent()) {
                return CommandDto.from(existing.get());
            }
        }
        Device device = devices.load(me, request.deviceId());
        DeviceCommand command = commands.saveAndFlush(
                DeviceCommand.request(device, request.action(), request.reason(), me.userId(), idempotencyKey));
        audit.record(me, "Command requested", command.label(), command.getId());
        return CommandDto.from(command);
    }

    @Transactional
    public CommandDto approve(MdmPrincipal me, UUID id) {
        DeviceCommand command = commands.findByIdAndTenantId(id, me.tenantId())
                .orElseThrow(() -> new NotFoundException("Command"));
        command.approve(me.userId(), properties.commands().requireIndependentApprover());
        audit.record(me, "Command approved", command.label(), command.getId());
        return CommandDto.from(commands.saveAndFlush(command));
    }
}
