package com.mdmtracker.api.device;

import com.mdmtracker.api.common.Ownership;
import com.mdmtracker.api.common.TenantOwnedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "device")
public class Device extends TenantOwnedEntity {

    private String name;
    private String model;
    private String platform = "Android";
    private String os;

    @Enumerated(EnumType.STRING)
    private Ownership ownership;

    @Column(name = "assigned_user")
    private String assignedUser;

    @Column(name = "group_name")
    private String groupName;

    /** Set by the server; real status will come from the provider sync. */
    @Enumerated(EnumType.STRING)
    private DeviceStatus status = DeviceStatus.PENDING_ENROLLMENT;

    @Column(name = "last_seen")
    private Instant lastSeen;

    @Column(name = "policy_name")
    private String policyName = "Unassigned";

    protected Device() {
    }

    /** Registers a device record pending provider sync (US-007). */
    public static Device register(UUID tenantId, DeviceDetails details) {
        Device d = new Device(tenantId);
        d.apply(details);
        d.lastSeen = Instant.now();
        return d;
    }

    private Device(UUID tenantId) {
        super(tenantId);
    }

    /** Metadata edit (US-008). Status, last-seen and policy are provider-owned. */
    public void apply(DeviceDetails details) {
        this.name = details.name().trim();
        this.model = details.model();
        this.os = details.os();
        this.ownership = details.ownership();
        this.assignedUser = details.assignedUser();
        this.groupName = details.groupName();
    }

    public String getName() { return name; }
    public String getModel() { return model; }
    public String getPlatform() { return platform; }
    public String getOs() { return os; }
    public Ownership getOwnership() { return ownership; }
    public String getAssignedUser() { return assignedUser; }
    public String getGroupName() { return groupName; }
    public DeviceStatus getStatus() { return status; }
    public Instant getLastSeen() { return lastSeen; }
    public String getPolicyName() { return policyName; }
}
