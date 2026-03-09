package com.mgryshenko.resource_service.errors.exceptions;

public class FileReadingException extends RuntimeException {

    private static final String PARSING_ERROR = "Failed to read file bytes";

    public FileReadingException() {
        super(PARSING_ERROR);
    }
}
