package com.mgryshenko.songs.services;

import com.mgryshenko.songs.errors.exceptions.SongAlreadyExistsException;
import com.mgryshenko.songs.errors.exceptions.SongNotFoundException;
import com.mgryshenko.songs.models.DeleteRequest;
import com.mgryshenko.songs.models.SongDto;
import com.mgryshenko.songs.models.SongEntity;
import com.mgryshenko.songs.models.SongIdDto;
import com.mgryshenko.songs.models.SongIdsDto;
import com.mgryshenko.songs.repositories.SongRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SongService {

    private final SongRepository songRepository;

    public SongService(SongRepository songRepository) {
        this.songRepository = songRepository;
    }

    public SongIdDto createSong(SongDto song) {
        songRepository.findById(song.getId())
                .ifPresent(existing -> {
                    throw new SongAlreadyExistsException(song.getId());
                });

        SongEntity entity = toEntity(song);
        SongEntity saved = songRepository.save(entity);

        return new SongIdDto(saved.getId());
    }

    public SongDto getSongById(String id) {
        return songRepository.findById(Long.valueOf(id))
                .map(this::toDto)
                .orElseThrow(() -> new SongNotFoundException(id));
    }

    public SongIdsDto deleteAll(@Valid DeleteRequest deletes) {
        List<Long> idsToDelete = deletes.getId().stream()
                .map(Long::valueOf)
                .map(songRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(SongEntity::getId)
                .toList();

        songRepository.deleteAllById(idsToDelete);

        return new SongIdsDto(idsToDelete);
    }

    private SongEntity toEntity(SongDto dto) {
        SongEntity entity = new SongEntity();
        entity.setId(dto.getId());
        entity.setName(dto.getName());
        entity.setArtist(dto.getArtist());
        entity.setAlbum(dto.getAlbum());
        entity.setDuration(dto.getDuration());
        entity.setYear(dto.getYear());
        return entity;
    }

    private SongDto toDto(SongEntity entity) {
        SongDto dto = new SongDto();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setArtist(entity.getArtist());
        dto.setAlbum(entity.getAlbum());
        dto.setDuration(entity.getDuration());
        dto.setYear(entity.getYear());
        return dto;
    }
}
