package com.mdmtracker.api.device;

import com.mdmtracker.api.audit.AuditService;
import com.mdmtracker.api.common.NotFoundException;
import com.mdmtracker.api.security.MdmPrincipal;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeviceService {

    private final DeviceRepository devices;
    private final AuditService audit;

    public DeviceService(DeviceRepository devices, AuditService audit) {
        this.devices = devices;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<DeviceDto> list(MdmPrincipal me) {
        return devices.findByTenantIdOrderByName(me.tenantId()).stream().map(DeviceDto::from).toList();
    }

    @Transactional(readOnly = true)
    public DeviceDto get(MdmPrincipal me, UUID id) {
        return DeviceDto.from(load(me, id));
    }

    /** Package-visible for the command orchestrator. */
    @Transactional(readOnly = true)
    public Device load(MdmPrincipal me, UUID id) {
        return devices.findByIdAndTenantId(id, me.tenantId()).orElseThrow(() -> new NotFoundException("Device"));
    }

    @Transactional
    public DeviceDto register(MdmPrincipal me, DeviceDetails details) {
        Device device = devices.save(Device.register(me.tenantId(), details));
        audit.record(me, "Device registered", device.getName(), device.getId());
        return DeviceDto.from(device);
    }

    @Transactional
    public DeviceDto update(MdmPrincipal me, UUID id, DeviceDetails details) {
        Device device = load(me, id);
        device.apply(details);
        audit.record(me, "Device updated", device.getName(), device.getId());
        return DeviceDto.from(devices.saveAndFlush(device));
    }
}
