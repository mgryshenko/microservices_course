package com.mgryshenko.resource_service.models;

public record ResourceDto(String fileName, byte[] data, long size) {}
