package com.devconnect.DevConnect.exception;

public class BusinessRuleViolationException extends RuntimeException {

    private final String violationCode;

    public BusinessRuleViolationException(String violationCode, String message) {
        super(message);
        this.violationCode = violationCode;
    }

    public String getViolationCode() {
        return violationCode;
    }
}
