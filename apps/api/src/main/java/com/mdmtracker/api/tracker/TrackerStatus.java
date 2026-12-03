package com.mdmtracker.api.tracker;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.mdmtracker.api.common.Labeled;

public enum TrackerStatus implements Labeled {
    NOT_STARTED("Not started"),
    IN_PROGRESS("In progress"),
    BLOCKED("Blocked"),
    DONE("Done"),
    OPEN("Open"),
    RESOLVED("Resolved");

    private final String label;

    TrackerStatus(String label) {
        this.label = label;
    }

    @Override
    @JsonValue
    public String label() {
        return label;
    }

    @JsonCreator
    public static TrackerStatus from(String value) {
        return Labeled.fromLabel(TrackerStatus.class, value);
    }
}
