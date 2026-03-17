package com.mgryshenko.resource_service.controllers;

import com.mgryshenko.resource_service.errors.exceptions.InvalidCsvIdsLengthException;
import com.mgryshenko.resource_service.errors.exceptions.InvalidIdFormatException;
import com.mgryshenko.resource_service.errors.exceptions.ResourceNotFoundException;
import com.mgryshenko.resource_service.models.ResourceIdDto;
import com.mgryshenko.resource_service.models.ResourceIds;
import com.mgryshenko.resource_service.services.ResourceService;
import org.apache.tika.metadata.HttpHeaders;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.notNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ResourceController.class)
class ResourceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ResourceService resourceService;

    @Test
    void createResource_returnsResourceId() throws Exception {
        when(resourceService.createResource(notNull())).thenReturn(new ResourceIdDto(1L));

        mockMvc.perform(post("/resources")
                        .contentType("audio/mpeg")
                        .content(new byte[]{0}))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void createResource_returnsBadRequest_whenWrongContentType() throws Exception {
        when(resourceService.getResource("1")).thenThrow(new ResourceNotFoundException("1"));

        mockMvc.perform(post("/resources")
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.errorMessage").value("Invalid file format: application/json. Only MP3 files are allowed"))
                .andExpect(jsonPath("$.errorCode").value("400"))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @Test
    void getById_returnsFileBytes() throws Exception {
        when(resourceService.getResource(notNull()))
                .thenReturn(new byte[10]);

        mockMvc.perform(get("/resources/{id}", "1"))
                .andExpect(status().isOk())
                .andExpect(header().longValue(HttpHeaders.CONTENT_LENGTH, 10))
                .andExpect(content().contentType("audio/mpeg"))
                .andExpect(content().bytes(new byte[10]));
    }

    @Test
    void getById_returnsNotFound_whenIdNotExists() throws Exception {
        when(resourceService.getResource(notNull())).thenThrow(new ResourceNotFoundException("1"));

        mockMvc.perform(get("/resources/{id}", "1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorMessage").value("Resource with ID=1 not found"))
                .andExpect(jsonPath("$.errorCode").value("404"))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @Test
    void getById_returnsBadRequest_whenIdHasLetters() throws Exception {
        when(resourceService.getResource(notNull())).thenThrow(new InvalidIdFormatException("ABC"));

        mockMvc.perform(get("/resources/{id}", "ABC"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorMessage").value("Invalid value 'ABC' for ID. Must be a positive integer"))
                .andExpect(jsonPath("$.errorCode").value("400"))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @Test
    void getById_returnsBadRequest_whenIdIsDecimal() throws Exception {
        when(resourceService.getResource(notNull())).thenThrow(new InvalidIdFormatException("1.1"));

        mockMvc.perform(get("/resources/{id}", "1.1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorMessage").value("Invalid value '1.1' for ID. Must be a positive integer"))
                .andExpect(jsonPath("$.errorCode").value("400"))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @Test
    void getById_returnsBadRequest_whenIdIsNegative() throws Exception {
        when(resourceService.getResource(notNull())).thenThrow(new InvalidIdFormatException("-1"));

        mockMvc.perform(get("/resources/{id}", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorMessage").value("Invalid value '-1' for ID. Must be a positive integer"))
                .andExpect(jsonPath("$.errorCode").value("400"))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @Test
    void getById_returnsBadRequest_whenIdIsZero() throws Exception {
        when(resourceService.getResource(notNull())).thenThrow(new InvalidIdFormatException("0"));

        mockMvc.perform(get("/resources/{id}", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorMessage").value("Invalid value '0' for ID. Must be a positive integer"))
                .andExpect(jsonPath("$.errorCode").value("400"))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @Test
    void deleteById_returnsOk_whenIdNotExists() throws Exception {
        when(resourceService.deleteAll(notNull())).thenReturn(new ResourceIds(List.of()));

        mockMvc.perform(delete("/resources").param("id", "99999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ids").isArray())
                .andExpect(jsonPath("$.ids").isEmpty());
    }

    @Test
    void deleteById_returnsBadRequest_whenIdHasLetters() throws Exception {
        when(resourceService.deleteAll(notNull())).thenThrow(InvalidCsvIdsLengthException.invalidFormat("V"));

        mockMvc.perform(delete("/resources").param("id", "1,2,3,4,V"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorMessage").value("Invalid ID format: 'V'. Only positive integers are allowed"))
                .andExpect(jsonPath("$.errorCode").value("400"))
                .andExpect(jsonPath("$.details").doesNotExist());
    }

    @Test
    void deleteById_returnsBadRequest_whenIdListIsTooLong() throws Exception {
        when(resourceService.deleteAll(notNull())).thenThrow(InvalidCsvIdsLengthException.invalidLength(208));

        mockMvc.perform(delete("/resources").param("id", "2147483647,2147483646,2147483645,2147483644,2147483643,2147483642,2147483641,2147483640,2147483639,2147483638,2147483637,2147483636,2147483635,2147483634,2147483633,2147483632,2147483631,2147483630,2147483629"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorMessage").value("CSV string is too long: received 208 characters, maximum allowed is 200"))
                .andExpect(jsonPath("$.errorCode").value("400"))
                .andExpect(jsonPath("$.details").doesNotExist());
    }
  
}