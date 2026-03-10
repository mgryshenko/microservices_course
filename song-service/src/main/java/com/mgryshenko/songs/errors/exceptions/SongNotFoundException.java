package com.mgryshenko.songs.errors.exceptions;

public class SongNotFoundException extends RuntimeException {
    private static final String MESSAGE = "Song metadata for ID=%s not found";

    public SongNotFoundException(String id) {
        super(MESSAGE.formatted(id));
    }
}
