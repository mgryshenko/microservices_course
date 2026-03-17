package com.mgryshenko.resource_service.errors.exceptions;

public class InvalidCsvIdsLengthException extends RuntimeException {

    private static final String INVALID_LENGTH_MESSAGE = "CSV string is too long: received %d characters, maximum allowed is 200";
    private static final String INVALID_FORMAT_MESSAGE = "Invalid ID format: '%s'. Only positive integers are allowed";

    public InvalidCsvIdsLengthException(String message) {
        super(message);
    }

    public static InvalidCsvIdsLengthException invalidLength(int length) {
        return new InvalidCsvIdsLengthException(String.format(INVALID_LENGTH_MESSAGE, length));
    }

    public static InvalidCsvIdsLengthException invalidFormat(String invalidId) {
        return new InvalidCsvIdsLengthException(String.format(INVALID_FORMAT_MESSAGE, invalidId));
    }
}
