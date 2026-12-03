package com.mdmtracker.api.common;

import java.util.Arrays;

/**
 * Enums exposed to the console by their human label (e.g. "Awaiting approval")
 * and stored in the database by constant name.
 */
public interface Labeled {

    String label();

    static <E extends Enum<E> & Labeled> E fromLabel(Class<E> type, String value) {
        return Arrays.stream(type.getEnumConstants())
                .filter(e -> e.label().equalsIgnoreCase(value) || e.name().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unknown " + type.getSimpleName() + ": " + value));
    }
}
