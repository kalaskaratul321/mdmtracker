package com.mdmtracker.api.common;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Ownership implements Labeled {
    CORPORATE("Corporate"),
    BYOD("BYOD");

    private final String label;

    Ownership(String label) {
        this.label = label;
    }

    @Override
    @JsonValue
    public String label() {
        return label;
    }

    @JsonCreator
    public static Ownership from(String value) {
        return Labeled.fromLabel(Ownership.class, value);
    }
}
