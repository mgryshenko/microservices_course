package com.mgryshenko.resource_service.errors.exceptions;

public class ResourceNotFoundException extends RuntimeException {
    private static final String MESSAGE = "Resource with ID=%s not found";

    public ResourceNotFoundException(String id) {
        super(MESSAGE.formatted(id));
    }
}
