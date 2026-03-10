package com.mgryshenko.songs.controllers;

import com.mgryshenko.songs.models.DeleteRequest;
import com.mgryshenko.songs.models.SongDto;
import com.mgryshenko.songs.models.SongIdDto;
import com.mgryshenko.songs.models.SongIdsDto;
import com.mgryshenko.songs.services.SongService;
import com.mgryshenko.songs.validation.ValidId;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/songs")
public class SongController {

    private final SongService songService;

    public SongController(SongService songService) {
        this.songService = songService;
    }

    @PostMapping
    public ResponseEntity<SongIdDto> createSong(@RequestBody @Valid SongDto song) {
        return ResponseEntity.ok(songService.createSong(song));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SongDto> getById(@PathVariable @ValidId String id) {
        return ResponseEntity.ok(songService.getSongById(id));
    }

    @DeleteMapping
    public ResponseEntity<SongIdsDto> delete(@Valid DeleteRequest deleteRequest) {
        return ResponseEntity.ok(songService.deleteAll(deleteRequest));
    }
}
