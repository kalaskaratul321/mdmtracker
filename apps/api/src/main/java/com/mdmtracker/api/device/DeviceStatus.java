package com.mdmtracker.api.device;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.mdmtracker.api.common.Labeled;

public enum DeviceStatus implements Labeled {
    PENDING_ENROLLMENT("Pending enrollment"),
    COMPLIANT("Compliant"),
    NON_COMPLIANT("Non-compliant"),
    OFFLINE("Offline"),
    UNKNOWN("Unknown");

    private final String label;

    DeviceStatus(String label) {
        this.label = label;
    }

    @Override
    @JsonValue
    public String label() {
        return label;
    }

    @JsonCreator
    public static DeviceStatus from(String value) {
        return Labeled.fromLabel(DeviceStatus.class, value);
    }
}
