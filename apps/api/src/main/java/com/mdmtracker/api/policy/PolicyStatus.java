package com.mdmtracker.api.policy;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.mdmtracker.api.common.Labeled;

public enum PolicyStatus implements Labeled {
    DRAFT("Draft"),
    PUBLISHED("Published");

    private final String label;

    PolicyStatus(String label) {
        this.label = label;
    }

    @Override
    @JsonValue
    public String label() {
        return label;
    }

    @JsonCreator
    public static PolicyStatus from(String value) {
        return Labeled.fromLabel(PolicyStatus.class, value);
    }
}
