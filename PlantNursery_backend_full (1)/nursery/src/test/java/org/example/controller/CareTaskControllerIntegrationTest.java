package org.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.CareTaskRequest;
import org.example.model.CareTask;
import org.example.model.CareTaskType;
import org.example.model.Collection;
import org.example.repository.CareTaskRepository;
import org.example.repository.CollectionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CareTaskControllerIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired CareTaskRepository careTaskRepository;
    @Autowired CollectionRepository collectionRepository;

    private Collection collection;
    private CareTask savedTask;

    @BeforeEach
    void setUp() {
        collection = collectionRepository.save(
                Collection.builder()
                        .name("Тестова Колекція")
                        .description("Опис")
                        .plantingDate(LocalDate.of(2025, 1, 1))
                        .harvestDate(LocalDate.of(2025, 12, 31))
                        .plants(new ArrayList<>())
                        .careTasks(new ArrayList<>())
                        .build());

        savedTask = careTaskRepository.save(
                CareTask.builder()
                        .name("Ранковий полив")
                        .description("Полив на світанку")
                        .scheduledAt(LocalDateTime.of(2025, 3, 15, 7, 0))
                        .type(CareTaskType.WATERING)
                        .collection(collection)
                        .build());
    }

    // ─── GET /api/v1/care-tasks ───────────────────────────────

    @Test
    void getAll_Returns200_WithNoFilters() throws Exception {
        mockMvc.perform(get("/api/v1/care-tasks")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("Ранковий полив"));
    }

    @Test
    void getAll_Returns200_FilteredByCollectionId() throws Exception {
        mockMvc.perform(get("/api/v1/care-tasks")
                        .param("collectionId", String.valueOf(collection.getId()))
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].collectionId").value(collection.getId()));
    }

    @Test
    void getAll_Returns200_FilteredByType() throws Exception {
        mockMvc.perform(get("/api/v1/care-tasks")
                        .param("type", "WATERING")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("WATERING"));
    }

    @Test
    void getAll_Returns200_EmptyList_WhenFilterDoesNotMatch() throws Exception {
        mockMvc.perform(get("/api/v1/care-tasks")
                        .param("type", "FERTILIZING")
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getAll_Returns401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/care-tasks"))
                .andExpect(status().isUnauthorized());
    }

    // ─── GET /api/v1/care-tasks/{id} ─────────────────────────

    @Test
    void getById_Returns200_WhenExists() throws Exception {
        mockMvc.perform(get("/api/v1/care-tasks/" + savedTask.getId())
                        .with(jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ранковий полив"))
                .andExpect(jsonPath("$.type").value("WATERING"))
                .andExpect(jsonPath("$.collectionName").value("Тестова Колекція"));
    }

    @Test
    void getById_Returns404_WhenNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/care-tasks/99999")
                        .with(jwt()))
                .andExpect(status().isNotFound());
    }

    // ─── POST /api/v1/care-tasks ──────────────────────────────

    @Test
    void create_Returns201_WhenValidRequest() throws Exception {
        CareTaskRequest request = new CareTaskRequest(
                "Внесення добрив",
                "Підживлення мінеральними добривами",
                LocalDateTime.of(2025, 6, 10, 18, 0),
                CareTaskType.FERTILIZING,
                collection.getId());

        mockMvc.perform(post("/api/v1/care-tasks")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Внесення добрив"))
                .andExpect(jsonPath("$.type").value("FERTILIZING"))
                .andExpect(jsonPath("$.collectionId").value(collection.getId()));
    }

    @Test
    void create_Returns401_WhenNotAuthenticated() throws Exception {
        CareTaskRequest request = new CareTaskRequest(
                "Завдання", "Опис",
                LocalDateTime.of(2025, 7, 1, 10, 0),
                CareTaskType.WATERING, collection.getId());

        mockMvc.perform(post("/api/v1/care-tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void create_Returns400_WhenNameIsBlank() throws Exception {
        CareTaskRequest request = new CareTaskRequest(
                "", "Опис",
                LocalDateTime.of(2025, 7, 1, 10, 0),
                CareTaskType.WATERING, collection.getId());

        mockMvc.perform(post("/api/v1/care-tasks")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_Returns404_WhenCollectionNotFound() throws Exception {
        CareTaskRequest request = new CareTaskRequest(
                "Завдання", "Опис",
                LocalDateTime.of(2025, 7, 1, 10, 0),
                CareTaskType.WATERING, 9999L);

        mockMvc.perform(post("/api/v1/care-tasks")
                        .with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    // ─── DELETE /api/v1/care-tasks/{id} ───────────────────────

    @Test
    void delete_Returns204_WhenTaskExists() throws Exception {
        mockMvc.perform(delete("/api/v1/care-tasks/" + savedTask.getId())
                        .with(jwt()))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_Returns404_WhenTaskNotFound() throws Exception {
        mockMvc.perform(delete("/api/v1/care-tasks/99999")
                        .with(jwt()))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_Returns401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(delete("/api/v1/care-tasks/" + savedTask.getId()))
                .andExpect(status().isUnauthorized());
    }
}
