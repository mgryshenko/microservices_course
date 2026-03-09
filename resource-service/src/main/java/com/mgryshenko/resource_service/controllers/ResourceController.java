package com.mgryshenko.resource_service.controllers;

import com.mgryshenko.resource_service.models.DeleteRequest;
import com.mgryshenko.resource_service.models.ResourceDto;
import com.mgryshenko.resource_service.models.ResourceIdDto;
import com.mgryshenko.resource_service.models.ResourceIds;
import com.mgryshenko.resource_service.services.ResourceService;
import com.mgryshenko.resource_service.validation.ValidId;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/resources")
public class ResourceController {

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @PostMapping(consumes = "audio/mpeg")
    public ResponseEntity<ResourceIdDto> create(@RequestBody byte[] fileBytes) {
        return ResponseEntity.ok(resourceService.createResource(fileBytes));
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> read(@PathVariable @ValidId String id) {
        ResourceDto resource = resourceService.getResource(id);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentLength(resource.size());
        headers.setContentDispositionFormData("attachment", resource.fileName());

        return ResponseEntity.ok().headers(headers).body(resource.data());
    }

    @DeleteMapping
    public ResponseEntity<ResourceIds> delete(@Valid DeleteRequest deleteRequest) {
        return ResponseEntity.ok(resourceService.deleteAll(deleteRequest));
    }
}
