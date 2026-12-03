package com.mdmtracker.api.security;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Locale;

/** The six tenant roles carried over from the prototype. */
public enum Role {
    OWNER,
    ADMIN,
    SECURITY,
    HELPDESK,
    AUDITOR,
    EMPLOYEE;

    @JsonValue
    public String value() {
        return name().toLowerCase(Locale.ROOT);
    }

    @JsonCreator
    public static Role from(String value) {
        return Role.valueOf(value.toUpperCase(Locale.ROOT));
    }

    public String authority() {
        return "ROLE_" + name();
    }
}
