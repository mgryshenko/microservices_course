package com.mgryshenko.resource_service.models;

public record SongRequest(
        Long id,
        String name,
        String artist,
        String album,
        String duration,
        String year
) {}
