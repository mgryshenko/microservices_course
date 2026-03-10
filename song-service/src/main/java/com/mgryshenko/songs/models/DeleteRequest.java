package com.mgryshenko.songs.models;

import com.mgryshenko.songs.validation.ValidId;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class DeleteRequest {

    @NotNull
    @Size(min = 1, max = 199, message = "Number of IDs should be less then 200")
    private List<@ValidId String> id;

    public List<String> getId() {
        return id;
    }

    public void setId(List<String> id) {
        this.id = id;
    }
}
