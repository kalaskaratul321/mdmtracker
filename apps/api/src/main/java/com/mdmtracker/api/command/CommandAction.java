package com.mdmtracker.api.command;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.mdmtracker.api.common.Labeled;

/**
 * Capability-aware action catalogue. No full-device wipe is offered: BYOD offboarding
 * uses work-profile retire. High-risk actions need approval before they are queued.
 */
public enum CommandAction implements Labeled {
    LOCK("Lock", true),
    REBOOT("Reboot", false),
    RETIRE_WORK_PROFILE("Retire work profile", true);

    private final String label;
    private final boolean requiresApproval;

    CommandAction(String label, boolean requiresApproval) {
        this.label = label;
        this.requiresApproval = requiresApproval;
    }

    @Override
    @JsonValue
    public String label() {
        return label;
    }

    public boolean requiresApproval() {
        return requiresApproval;
    }

    @JsonCreator
    public static CommandAction from(String value) {
        return Labeled.fromLabel(CommandAction.class, value);
    }
}
