package com.mdmtracker.api.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.mdmtracker.api.common.Labeled;

public enum CommandState implements Labeled {
    AWAITING_APPROVAL("Awaiting approval"),
    QUEUED("Queued"),
    DISPATCHED("Dispatched"),
    PROVIDER_ACCEPTED("Provider accepted"),
    ACKNOWLEDGED("Device acknowledged"),
    SUCCEEDED("Succeeded"),
    FAILED("Failed"),
    EXPIRED("Expired");

    private final String label;

    CommandState(String label) {
        this.label = label;
    }

    @Override
    @JsonValue
    public String label() {
        return label;
    }

    @JsonCreator
    public static CommandState from(String value) {
        return Labeled.fromLabel(CommandState.class, value);
    }
}
