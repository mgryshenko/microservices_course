package com.mgryshenko.songs.errors.exceptions;

public class SongAlreadyExistsException extends RuntimeException {
    private static final String MESSAGE = "Metadata for resource ID=%d already exists";

    public SongAlreadyExistsException(Long id) {
        super(MESSAGE.formatted(id));
    }
}
