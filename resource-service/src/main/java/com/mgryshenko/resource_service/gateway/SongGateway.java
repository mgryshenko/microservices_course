package com.mgryshenko.resource_service.gateway;

import com.mgryshenko.resource_service.models.SongRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SongGateway {

    private static final String SONGS_BASE_PATH = "/songs";

    @Value("${song-service.baseUrl}")
    private String baseUrl;

    private final RestTemplate restTemplate;

    public SongGateway(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void createSong(SongRequest song) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<SongRequest> entity = new HttpEntity<>(song, headers);

        restTemplate.postForObject(baseUrl + SONGS_BASE_PATH, entity, Void.class);
    }

    public void deleteAll(List<Long> ids) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String csvIds = ids.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
        String deleteUrl = UriComponentsBuilder.fromUriString(baseUrl + SONGS_BASE_PATH)
                .queryParam("id", csvIds)
                .toUriString();

        restTemplate.delete(deleteUrl);
    }
}
