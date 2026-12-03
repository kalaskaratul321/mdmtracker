package com.mdmtracker.api.command;

import com.mdmtracker.api.common.BusinessRuleException;
import com.mdmtracker.api.common.TenantOwnedEntity;
import com.mdmtracker.api.device.Device;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * A remote command request. Requested → (approval) → queued → dispatched → provider
 * accepted → acknowledged → succeeded/failed/expired. Dispatch needs the Android
 * Enterprise adapter, which is not connected yet, so commands stop at "Queued".
 */
@Entity
@Table(name = "device_command")
public class DeviceCommand extends TenantOwnedEntity {

    @Column(name = "device_id", nullable = false, updatable = false)
    private UUID deviceId;

    @Column(name = "device_name", nullable = false, updatable = false)
    private String deviceName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private CommandAction action;

    @Column(nullable = false, updatable = false)
    private String reason;

    @Enumerated(EnumType.STRING)
    private CommandState state;

    @Column(name = "requested_by", nullable = false, updatable = false)
    private UUID requestedBy;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @Column(name = "approved_at")
    private Instant approvedAt;

    @Column(name = "idempotency_key", updatable = false)
    private String idempotencyKey;

    protected DeviceCommand() {
    }

    public static DeviceCommand request(Device device, CommandAction action, String reason, UUID requestedBy,
                                        String idempotencyKey) {
        DeviceCommand c = new DeviceCommand(device.getTenantId());
        c.deviceId = device.getId();
        c.deviceName = device.getName();
        c.action = action;
        c.reason = reason.trim();
        c.requestedBy = requestedBy;
        c.idempotencyKey = idempotencyKey;
        c.state = action.requiresApproval() ? CommandState.AWAITING_APPROVAL : CommandState.QUEUED;
        return c;
    }

    private DeviceCommand(UUID tenantId) {
        super(tenantId);
    }

    public void approve(UUID approver, boolean requireIndependentApprover) {
        if (state != CommandState.AWAITING_APPROVAL) {
            throw new BusinessRuleException("COMMAND_NOT_AWAITING_APPROVAL",
                    "Only commands awaiting approval can be approved.");
        }
        if (requireIndependentApprover && approver.equals(requestedBy)) {
            throw new BusinessRuleException("INDEPENDENT_APPROVER_REQUIRED",
                    "A different administrator must approve this command.");
        }
        this.state = CommandState.QUEUED;
        this.approvedBy = approver;
        this.approvedAt = Instant.now();
    }

    public String label() {
        return action.label() + " · " + deviceName;
    }

    public UUID getDeviceId() { return deviceId; }
    public String getDeviceName() { return deviceName; }
    public CommandAction getAction() { return action; }
    public String getReason() { return reason; }
    public CommandState getState() { return state; }
    public UUID getRequestedBy() { return requestedBy; }
    public UUID getApprovedBy() { return approvedBy; }
    public Instant getApprovedAt() { return approvedAt; }
}
