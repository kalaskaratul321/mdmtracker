package com.mdmtracker.api.common;

/** A request that is well-formed but conflicts with a domain rule (HTTP 409). */
public class BusinessRuleException extends RuntimeException {

    private final String code;

    public BusinessRuleException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
