package com.mgryshenko.songs.errors.exceptions;

public class SongAlreadyExistsException extends RuntimeException {
    private static final String MESSAGE = "Song with provided ID=%d is already exist";

    public SongAlreadyExistsException(Long id) {
        super(MESSAGE.formatted(id));
    }
}
