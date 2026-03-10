package com.mgryshenko.songs.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SongDto {

    @NotNull
    @Min(value = 0, message = "ID should be a positive integer number")
    private Long id;
    @NotNull
    @Size(min = 1, max = 100, message = "Should not be empty or exceed 100 characters")
    private String name;
    @NotNull
    @Size(min = 1, max = 100, message = "Should not be empty or exceed 100 characters")
    private String artist;
    @NotNull
    @Size(min = 1, max = 100, message = "Should not be empty or exceed 100 characters")
    private String album;
    @NotNull
    @Pattern(regexp = "^\\d+:[0-5][0-9]$", message = "Duration should have 'mm:ss' format with leading zeroes")
    private String duration;
    @NotNull
    @Pattern(regexp = "^(19|20)\\d{2}", message = "Year should be between 1900-2099")
    private String year;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getAlbum() {
        return album;
    }

    public void setAlbum(String album) {
        this.album = album;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }
}
