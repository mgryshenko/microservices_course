package com.mgryshenko.resource_service.errors.exceptions;

public class InvalidIdFormatException extends RuntimeException {

    private static final String INVALID_FORMAT_MESSAGE = "Invalid value '%s' for ID. Must be a positive integer";

    public InvalidIdFormatException(String value) {
        super(INVALID_FORMAT_MESSAGE.formatted(value));
    }
}
