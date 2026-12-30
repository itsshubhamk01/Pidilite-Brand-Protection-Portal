package com.caseportal.exception;

public class AccessDeniedForCaseException extends RuntimeException {
    public AccessDeniedForCaseException(String message) {
        super(message);
    }
}
