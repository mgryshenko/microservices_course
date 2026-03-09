package com.mgryshenko.resource_service.gateway;

import com.mgryshenko.resource_service.models.SongRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class SongGateway {

    private static final String CREATE_SONG_PATH = "/songs";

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

        restTemplate.postForObject(baseUrl + CREATE_SONG_PATH, entity, Void.class);
    }
}
