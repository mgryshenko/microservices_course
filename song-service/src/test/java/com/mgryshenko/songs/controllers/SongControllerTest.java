package com.mgryshenko.songs.controllers;

import com.mgryshenko.songs.errors.exceptions.InvalidCsvIdsLengthException;
import com.mgryshenko.songs.errors.exceptions.InvalidIdFormatException;
import com.mgryshenko.songs.errors.exceptions.SongAlreadyExistsException;
import com.mgryshenko.songs.errors.exceptions.SongNotFoundException;
import com.mgryshenko.songs.models.SongDto;
import com.mgryshenko.songs.models.SongIdDto;
import com.mgryshenko.songs.models.SongIdsDto;
import com.mgryshenko.songs.services.SongService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.notNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SongController.class)
class SongControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SongService songService;

    @Test
    void createSong_returnsSongId() throws Exception {
        when(songService.createSong(notNull())).thenReturn(new SongIdDto(123L));

        mockMvc.perform(post("/songs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildSongDto(Map.of())))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.id").value(123));
    }

    @Test
    void createSong_returnsBadRequest_whenInvalidDurationAndYear() throws Exception {
        when(songService.createSong(notNull())).thenReturn(new SongIdDto(123L));

        mockMvc.perform(post("/songs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildSongDto(Map.of(
                                "duration", "02:77",
                                "year", "01977"
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.errorMessage").value("Validation error"))
                .andExpect(jsonPath("$.errorCode").value("400"))
                .andExpect(jsonPath("$.details").exists())
                .andExpect(jsonPath("$.details.duration").value("Duration must be in mm:ss format with leading zeros"))
                .andExpect(jsonPath("$.details.year").value("Year must be between 1900 and 2099"));
    }

    @Test
    void createSong_returnsBadRequest_whenInvalidDurationDelimiter() throws Exception {
        when(songService.createSong(notNull())).thenReturn(new SongIdDto(123L));

        mockMvc.perform(post("/songs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildSongDto(Map.of("duration", "0299"))))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.errorMessage").value("Validation error"))
                .andExpect(jsonPath("$.errorCode").value("400"))
                .andExpect(jsonPath("$.details").exists())
                .andExpect(jsonPath("$.details.duration").value("Duration must be in mm:ss format with leading zeros"))
                .andExpect(jsonPath("$.details.year").doesNotExist());
    }

    @Test
    void createSong_returnsBadRequest_whenInvalidDurationFormat() throws Exception {
        when(songService.createSong(notNull())).thenReturn(new SongIdDto(123L));

        mockMvc.perform(post("/songs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildSongDto(Map.of("duration", "35"))))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.errorMessage").value("Validation error"))
                .andExpect(jsonPath("$.errorCode").value("400"))
                .andExpect(jsonPath("$.details").exists())
                .andExpect(jsonPath("$.details.duration").value("Duration must be in mm:ss format with leading zeros"))
                .andExpect(jsonPath("$.details.year").doesNotExist());
    }

    @Test
    void createSong_returnsBadRequest_whenInvalidYear() throws Exception {
        when(songService.createSong(notNull())).thenReturn(new SongIdDto(123L));

        mockMvc.perform(post("/songs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildSongDto(Map.of("year", "1"))))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.errorMessage").value("Validation error"))
                .andExpect(jsonPath("$.errorCode").value("400"))
                .andExpect(jsonPath("$.details").exists())
                .andExpect(jsonPath("$.details.year").value("Year must be between 1900 and 2099"));
    }

    @Test
    void createSong_returnsBadRequest_whenFieldsEmpty() throws Exception {
        when(songService.createSong(notNull())).thenReturn(new SongIdDto(123L));

        mockMvc.perform(post("/songs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildSongDto(Map.of(
                                "name", "",
                                "artist", "",
                                "album", "",
                                "duration", "",
                                "year", ""
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.errorMessage").value("Validation error"))
                .andExpect(jsonPath("$.errorCode").value("400"))
                .andExpect(jsonPath("$.details").exists())
                .andExpect(jsonPath("$.details.name").value("Song name must be between 1 and 100 characters"))
                .andExpect(jsonPath("$.details.artist").value("Artist name must be between 1 and 100 characters"))
                .andExpect(jsonPath("$.details.album").value("Album name must be between 1 and 100 characters"))
                .andExpect(jsonPath("$.details.duration").value("Duration must be in mm:ss format with leading zeros"))
                .andExpect(jsonPath("$.details.year").value("Year must be between 1900 and 2099"));
    }

    @Test
    void createSong_returnsBadRequest_whenNameIsMissing() throws Exception {
        when(songService.createSong(notNull())).thenReturn(new SongIdDto(123L));

        mockMvc.perform(post("/songs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildSongDto(Map.of()).replace("name", "test")))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.errorMessage").value("Validation error"))
                .andExpect(jsonPath("$.errorCode").value("400"))
                .andExpect(jsonPath("$.details").exists())
                .andExpect(jsonPath("$.details.name").value("Song name is required"));
    }

    @Test
    void createSong_returnsBadRequest_whenFieldsAreMissing() throws Exception {
        when(songService.createSong(notNull())).thenReturn(new SongIdDto(123L));

        mockMvc.perform(post("/songs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\": 102}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.errorMessage").value("Validation error"))
                .andExpect(jsonPath("$.errorCode").value("400"))
                .andExpect(jsonPath("$.details").exists())
                .andExpect(jsonPath("$.details.name").value("Song name is required"))
                .andExpect(jsonPath("$.details.artist").value("Artist name is required"))
                .andExpect(jsonPath("$.details.album").value("Album name is required"))
                .andExpect(jsonPath("$.details.duration").value("Duration is required"))
                .andExpect(jsonPath("$.details.year").value("Year is required"));
    }

    @Test
    void createSong_returnsConflict_whenProvidedIdExists() throws Exception {
        when(songService.createSong(notNull())).thenThrow(new SongAlreadyExistsException(102L));

        mockMvc.perform(post("/songs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildSongDto(Map.of("id", "102"))))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.errorMessage").value("Metadata for resource ID=102 already exists"))
                .andExpect(jsonPath("$.errorCode").value("409"))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @Test
    void getById_returnsNotFound_whenSongDoesntExist() throws Exception {
        when(songService.getSongById("99999")).thenThrow(new SongNotFoundException("99999"));

        mockMvc.perform(get("/songs/{id}", "99999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.errorMessage").value("Song metadata for ID=99999 not found"))
                .andExpect(jsonPath("$.errorCode").value("404"))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @Test
    void getById_returnsBadRequest_whenIdHasLetters() throws Exception {
        when(songService.getSongById("ABC")).thenThrow(new InvalidIdFormatException("ABC"));

        mockMvc.perform(get("/songs/{id}", "ABC"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.errorMessage").value("Invalid value 'ABC' for ID. Must be a positive integer"))
                .andExpect(jsonPath("$.errorCode").value("400"))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @Test
    void getById_returnsBadRequest_whenIdIsDecimal() throws Exception {
        when(songService.getSongById("1.1")).thenThrow(new InvalidIdFormatException("1.1"));

        mockMvc.perform(get("/songs/{id}", "1.1"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.errorMessage").value("Invalid value '1.1' for ID. Must be a positive integer"))
                .andExpect(jsonPath("$.errorCode").value("400"))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @Test
    void getById_returnsBadRequest_whenIdIsNegative() throws Exception {
        when(songService.getSongById("-1")).thenThrow(new InvalidIdFormatException("-1"));

        mockMvc.perform(get("/songs/{id}", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.errorMessage").value("Invalid value '-1' for ID. Must be a positive integer"))
                .andExpect(jsonPath("$.errorCode").value("400"))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @Test
    void getById_returnsBadRequest_whenIdIsZero() throws Exception {
        when(songService.getSongById("0")).thenThrow(new InvalidIdFormatException("0"));

        mockMvc.perform(get("/songs/{id}", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.errorMessage").value("Invalid value '0' for ID. Must be a positive integer"))
                .andExpect(jsonPath("$.errorCode").value("400"))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @Test
    void deleteById_returnsEmptyArray_whenNothingDeleted() throws Exception {
        when(songService.deleteAll(notNull())).thenReturn(new SongIdsDto(List.of()));

        mockMvc.perform(delete("/songs").param("id", "99999"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.ids").isArray())
                .andExpect(jsonPath("$.ids").isEmpty());
    }

    @Test
    void deleteById_returnsBadRequest_whenIdHasLetters() throws Exception {
        when(songService.deleteAll(notNull())).thenThrow(InvalidCsvIdsLengthException.invalidFormat("V"));

        mockMvc.perform(delete("/songs").param("id", "1,2,3,4,V"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorMessage").value("Invalid ID format: 'V'. Only positive integers are allowed"))
                .andExpect(jsonPath("$.errorCode").value("400"))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @Test
    void deleteById_returnsBadRequest_whenIdListIsTooLong() throws Exception {
        when(songService.deleteAll(notNull())).thenThrow(InvalidCsvIdsLengthException.invalidLength(208));

        mockMvc.perform(delete("/songs").param("id", "2147483647,2147483646,2147483645,2147483644,2147483643,2147483642,2147483641,2147483640,2147483639,2147483638,2147483637,2147483636,2147483635,2147483634,2147483633,2147483632,2147483631,2147483630,2147483629"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorMessage").value("CSV string is too long: received 208 characters, maximum allowed is 200"))
                .andExpect(jsonPath("$.errorCode").value("400"))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    private String buildSongDto(Map<String, String> fields) {
        SongDto songDto = new SongDto();
        songDto.setId(Long.parseLong(fields.getOrDefault("id", "102")));
        songDto.setName(fields.getOrDefault("name", "We are the champions"));
        songDto.setArtist(fields.getOrDefault("artist", "Queen"));
        songDto.setAlbum(fields.getOrDefault("album", "News of the world"));
        songDto.setDuration(fields.getOrDefault("duration", "02:55"));
        songDto.setYear(fields.getOrDefault("year", "1977"));
        return objectMapper.writeValueAsString(songDto);
    }
}