package com.mgryshenko.resource_service.services;

import com.mgryshenko.resource_service.errors.exceptions.FileMetadataException;
import com.mgryshenko.resource_service.errors.exceptions.FileReadingException;
import com.mgryshenko.resource_service.errors.exceptions.ResourceNotFoundException;
import com.mgryshenko.resource_service.gateway.SongGateway;
import com.mgryshenko.resource_service.models.DeleteRequest;
import com.mgryshenko.resource_service.models.ResourceDto;
import com.mgryshenko.resource_service.models.ResourceEntity;
import com.mgryshenko.resource_service.models.ResourceIdDto;
import com.mgryshenko.resource_service.models.ResourceIds;
import com.mgryshenko.resource_service.models.SongRequest;
import com.mgryshenko.resource_service.repositories.ResourceRepository;
import jakarta.transaction.Transactional;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class ResourceService {

    private static final String FILENAME_PATTERN = "%d.mp3";
    private static final String CONTENT_TYPE_KEY = "Content-Type";
    private static final String CONTENT_TYPE_VALUE = "audio/mpeg";
    private static final String TITLE_KEY = "dc:title";
    private static final String ARTIST_KEY = "xmpDM:artist";
    private static final String ALBUM_KEY = "xmpDM:album";
    private static final String DURATION_KEY = "xmpDM:duration";
    private static final String YEAR_KEY = "xmpDM:releaseDate";
    private static final Set<String> METADATA_KEYS_REQUIRED = Set.of(
            CONTENT_TYPE_KEY,  ARTIST_KEY, ALBUM_KEY, TITLE_KEY, DURATION_KEY, YEAR_KEY
    );

    private final ResourceRepository resourceRepository;
    private final SongGateway songGateway;

    public ResourceService(ResourceRepository resourceRepository, SongGateway songGateway) {
        this.resourceRepository = resourceRepository;
        this.songGateway = songGateway;
    }

    @Transactional
    public ResourceIdDto createResource(byte[] fileBytes) {
        Map<String, String> metadata = extractMetadata(fileBytes);
        validateMetadata(metadata);

        ResourceEntity entity = new ResourceEntity();
        entity.setData(fileBytes);
        entity.setSize(fileBytes.length);
        ResourceEntity saved = resourceRepository.save(entity);

        SongRequest song = mapToSong(metadata, saved.getId());
        songGateway.createSong(song);

        return new  ResourceIdDto(saved.getId());
    }

    public ResourceDto getResource(String id) {
        ResourceEntity entity = resourceRepository.findById(Long.valueOf(id))
                .orElseThrow(() -> new ResourceNotFoundException(id));

        return new ResourceDto(buildFileName(entity.getId()), entity.getData(), entity.getSize());
    }

    private String buildFileName(Long id) {
        return FILENAME_PATTERN.formatted(id);
    }

    public ResourceIds deleteAll(DeleteRequest deletes) {
        List<Long> idsToDelete = deletes.getId().stream()
                .map(Long::valueOf)
                .map(resourceRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(ResourceEntity::getId)
                .toList();

        resourceRepository.deleteAllById(idsToDelete);

        return new ResourceIds(idsToDelete);
    }

    private SongRequest mapToSong(Map<String, String> metadata, Long id) {
        return new SongRequest(
                id,
                metadata.get(TITLE_KEY),
                metadata.get(ARTIST_KEY),
                metadata.get(ALBUM_KEY),
                formatDuration(metadata.get(DURATION_KEY)),
                metadata.get(YEAR_KEY)
        );
    }

    private void validateMetadata(Map<String, String> metadata) {
        List<String> missingKeys = METADATA_KEYS_REQUIRED.stream()
                .filter(key -> !metadata.containsKey(key))
                .toList();
        if (!missingKeys.isEmpty()) {
            throw FileMetadataException.withMissingKeys(missingKeys);
        }

        String contentType = metadata.get(CONTENT_TYPE_KEY);
        if (!CONTENT_TYPE_VALUE.equals(contentType)) {
            throw FileMetadataException.withWrongType(contentType, CONTENT_TYPE_VALUE);
        }

        try {
            formatDuration(metadata.get(DURATION_KEY));
        } catch (Exception e) {
            throw FileMetadataException.withWrongDuration(DURATION_KEY);
        }
    }

    private Map<String, String> extractMetadata(byte[] fileData) {
        Map<String, String> result = new HashMap<>();

        try {
            BodyContentHandler handler = new BodyContentHandler();
            Metadata metadata = new Metadata();
            ParseContext context = new ParseContext();
            AutoDetectParser parser = new AutoDetectParser();
            parser.parse(new ByteArrayInputStream(fileData), handler, metadata, context);

            for (String name : metadata.names()) {
                result.put(name, metadata.get(name));
            }
        } catch (Exception ignored) {
            throw new FileReadingException();
        }

        return result;
    }

    private String formatDuration(String duration) {
        double seconds = Double.parseDouble(duration);
        int totalSeconds = (int) Math.round(seconds);
        int minutes = totalSeconds / 60;
        int secs = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, secs);
    }
}
