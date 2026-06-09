package org.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.CollectionRequest;
import org.example.model.Species;
import org.example.model.Collection;
import org.example.repository.SpeciesRepository;
import org.example.repository.CollectionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CollectionControllerIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired CollectionRepository collectionRepository;
    @Autowired SpeciesRepository speciesRepository;

    private Species species;
    private Collection savedCollection;

    @BeforeEach
    void setUp() {
        species = speciesRepository.save(
                Species.builder().name("Тест-вид").build());

        savedCollection = collectionRepository.save(
                Collection.builder()
                        .name("Весняна клумба")
                        .description("Сезонні квіти")
                        .plantingDate(LocalDate.of(2025, 1, 1))
                        .harvestDate(LocalDate.of(2025, 6, 30))
                        .plants(new ArrayList<>())
                        .careTasks(new ArrayList<>())
                        .build());
    }

    // ─── GET /api/v1/collections ──────────────────────────────

    @Test
    void getAll_Returns200_WithCollections() throws Exception {
        mockMvc.perform(get("/api/v1/collections")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("Весняна клумба"));
    }

    @Test
    void getAll_Returns401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/collections"))
                .andExpect(status().isUnauthorized());
    }

    // ─── GET /api/v1/collections/{id} ─────────────────────────

    @Test
    void getById_Returns200_WhenExists() throws Exception {
        mockMvc.perform(get("/api/v1/collections/" + savedCollection.getId())
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Весняна клумба"))
                .andExpect(jsonPath("$.description").value("Сезонні квіти"));
    }

    @Test
    void getById_Returns404_WhenNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/collections/99999")
                        .with(jwt()))
                .andExpect(status().isNotFound());
    }

    // ─── POST /api/v1/collections ─────────────────────────────

    @Test
    void create_Returns201_WithoutSpecies() throws Exception {
        CollectionRequest request = new CollectionRequest(
                "Овочеві грядки", "Розсада томатів",
                LocalDate.of(2025, 3, 1), null,
                null, null);

        mockMvc.perform(post("/api/v1/collections")
                        .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_read")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Овочеві грядки"))
                .andExpect(jsonPath("$.speciesName").isEmpty());
    }

    @Test
    void create_Returns201_WithSpecies() throws Exception {
        CollectionRequest request = new CollectionRequest(
                "З видом", "Опис",
                LocalDate.of(2025, 5, 1), LocalDate.of(2025, 8, 31),
                species.getId(), null);

        mockMvc.perform(post("/api/v1/collections")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.speciesName").value("Тест-вид"));
    }

    @Test
    void create_Returns400_WhenNameIsBlank() throws Exception {
        CollectionRequest request = new CollectionRequest(
                "", "Опис", null, null, null, null);

        mockMvc.perform(post("/api/v1/collections")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_Returns401_WhenNotAuthenticated() throws Exception {
        CollectionRequest request = new CollectionRequest(
                "Колекція", "Опис", null, null, null, null);

        mockMvc.perform(post("/api/v1/collections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void create_Returns404_WhenSpeciesNotFound() throws Exception {
        CollectionRequest request = new CollectionRequest(
                "Колекція", "Опис", null, null, 9999L, null);

        mockMvc.perform(post("/api/v1/collections")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    // ─── PUT /api/v1/collections/{id} ─────────────────────────

    @Test
    void update_Returns200_WhenCollectionExists() throws Exception {
        CollectionRequest request = new CollectionRequest(
                "Оновлена назва", "Новий опис",
                LocalDate.of(2025, 4, 1), LocalDate.of(2025, 9, 1),
                null, null);

        mockMvc.perform(put("/api/v1/collections/" + savedCollection.getId())
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Оновлена назва"));
    }

    @Test
    void update_Returns404_WhenCollectionNotFound() throws Exception {
        CollectionRequest request = new CollectionRequest(
                "Назва", "Опис", null, null, null, null);

        mockMvc.perform(put("/api/v1/collections/99999")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void update_Returns401_WhenNotAuthenticated() throws Exception {
        CollectionRequest request = new CollectionRequest(
                "Назва", "Опис", null, null, null, null);

        mockMvc.perform(put("/api/v1/collections/" + savedCollection.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    // ─── DELETE /api/v1/collections/{id} ──────────────────────

    @Test
    void delete_Returns204_WhenCollectionExists() throws Exception {
        mockMvc.perform(delete("/api/v1/collections/" + savedCollection.getId())
                        .with(jwt()))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_Returns404_WhenCollectionNotFound() throws Exception {
        mockMvc.perform(delete("/api/v1/collections/99999")
                        .with(jwt()))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_Returns401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(delete("/api/v1/collections/" + savedCollection.getId()))
                .andExpect(status().isUnauthorized());
    }
}
