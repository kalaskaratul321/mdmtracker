package com.mdmtracker.api.common;

/** Also used for rows in another tenant, so their existence is never revealed. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String what) {
        super(what + " not found");
    }
}
