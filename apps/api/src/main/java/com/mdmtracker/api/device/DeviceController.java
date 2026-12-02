package com.mdmtracker.api.device;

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
@RequestMapping("/api/v1/devices")
@Tag(name = "Devices")
public class DeviceController {

    private final DeviceService devices;

    public DeviceController(DeviceService devices) {
        this.devices = devices;
    }

    @GetMapping
    @PreAuthorize(Roles.READ)
    @Operation(operationId = "listDevices")
    public List<DeviceDto> list(@AuthenticationPrincipal MdmPrincipal me) {
        return devices.list(me);
    }

    @GetMapping("/{id}")
    @PreAuthorize(Roles.READ)
    @Operation(operationId = "getDevice")
    public DeviceDto get(@AuthenticationPrincipal MdmPrincipal me, @PathVariable UUID id) {
        return devices.get(me, id);
    }

    @PostMapping
    @PreAuthorize(Roles.MANAGE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(operationId = "registerDevice", summary = "Register a device pending provider sync")
    public DeviceDto register(@AuthenticationPrincipal MdmPrincipal me, @Valid @RequestBody DeviceDetails body) {
        return devices.register(me, body);
    }

    @PutMapping("/{id}")
    @PreAuthorize(Roles.MANAGE)
    @Operation(operationId = "updateDevice", summary = "Edit device metadata")
    public DeviceDto update(@AuthenticationPrincipal MdmPrincipal me, @PathVariable UUID id,
                            @Valid @RequestBody DeviceDetails body) {
        return devices.update(me, id, body);
    }
}
