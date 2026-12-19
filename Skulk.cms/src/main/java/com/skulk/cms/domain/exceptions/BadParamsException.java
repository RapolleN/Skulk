package com.skulk.cms.domain.exceptions;

public class BadParamsException extends RuntimeException {
    public BadParamsException(String message) {
        super(message);
    }
}
