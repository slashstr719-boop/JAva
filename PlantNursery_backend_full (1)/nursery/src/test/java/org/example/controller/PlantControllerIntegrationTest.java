package org.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.PlantRequest;
import org.example.model.Plant;
import org.example.model.Species;
import org.example.model.User;
import org.example.repository.PlantRepository;
import org.example.repository.SpeciesRepository;
import org.example.repository.UserRepository;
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

import java.util.Map;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PlantControllerIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired PlantRepository plantRepository;
    @Autowired SpeciesRepository speciesRepository;
    @Autowired UserRepository userRepository;

    private Species species;
    private User owner;

    @BeforeEach
    void setUp() {
        species = speciesRepository.save(
                Species.builder().name("Тест-вид").build());
        owner = userRepository.save(
                User.builder().email("owner@test.com").name("Test Owner").build());
    }

    // ─── GET /api/v1/plants — публічний доступ ─────────────

    @Test
    void getAll_ReturnsEmptyList_WhenNoPlants() throws Exception {
        mockMvc.perform(get("/api/v1/plants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getAll_ReturnsPlants_WithYearFilter() throws Exception {
        plantRepository.save(Plant.builder()
                .name("Троянда").description("Опис").plantedYear(2020)
                .bedLocation("Грядка 3").owner(owner).species(species).build());

        mockMvc.perform(get("/api/v1/plants").param("year", "2020"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Троянда"))
                .andExpect(jsonPath("$[0].plantedYear").value(2020));
    }

    @Test
    void getAll_ReturnsEmptyList_WhenYearDoesNotMatch() throws Exception {
        plantRepository.save(Plant.builder()
                .name("Троянда").description("Опис").plantedYear(2020)
                .bedLocation("Грядка 3").owner(owner).species(species).build());

        mockMvc.perform(get("/api/v1/plants").param("year", "1800"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    // ─── POST /api/v1/plants ───────────────────────────────

    @Test
    void create_Returns201_WhenValidRequest() throws Exception {
        PlantRequest request = new PlantRequest(
                "Томат Черрі", "Розсада томатів", "http://img.url", 2025, "Теплиця 1",
                species.getId());

        mockMvc.perform(post("/api/v1/plants")
                        .with(jwt().jwt(j -> j.claims(c -> c.putAll(
                                Map.of("email", "owner@test.com", "name", "Test Owner"))))
                                .authorities(new SimpleGrantedAuthority("SCOPE_read")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Томат Черрі"))
                .andExpect(jsonPath("$.speciesName").value("Тест-вид"))
                .andExpect(jsonPath("$.ownerName").value("Test Owner"));
    }

    @Test
    void create_Returns401_WhenNotAuthenticated() throws Exception {
        PlantRequest request = new PlantRequest(
                "Томат", "Опис", "url", 2025, "Теплиця 1", species.getId());

        mockMvc.perform(post("/api/v1/plants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void create_Returns400_WhenNameIsBlank() throws Exception {
        PlantRequest request = new PlantRequest(
                "", "Опис", "url", 2025, "Теплиця 1", species.getId());

        mockMvc.perform(post("/api/v1/plants")
                        .with(jwt().jwt(j -> j.claims(c -> c.putAll(
                                Map.of("email", "owner@test.com", "name", "Test Owner")))))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_Returns404_WhenSpeciesNotFound() throws Exception {
        PlantRequest request = new PlantRequest(
                "Томат", "Опис", "url", 2025, "Теплиця 1", 9999L);

        mockMvc.perform(post("/api/v1/plants")
                        .with(jwt().jwt(j -> j.claims(c -> c.putAll(
                                Map.of("email", "owner@test.com", "name", "Test Owner")))))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    // ─── DELETE /api/v1/plants/{id} ────────────────────────

    @Test
    void delete_Returns204_WhenOwnerDeletes() throws Exception {
        Plant plant = plantRepository.save(Plant.builder()
                .name("Троянда").description("Опис").plantedYear(2020)
                .bedLocation("Грядка 3").owner(owner).species(species).build());

        mockMvc.perform(delete("/api/v1/plants/" + plant.getId())
                        .with(jwt().jwt(j -> j.claims(c -> c.putAll(
                                Map.of("email", "owner@test.com", "name", "Test Owner"))))))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_Returns403_WhenNotOwner() throws Exception {
        Plant plant = plantRepository.save(Plant.builder()
                .name("Троянда").description("Опис").plantedYear(2020)
                .bedLocation("Грядка 3").owner(owner).species(species).build());

        mockMvc.perform(delete("/api/v1/plants/" + plant.getId())
                        .with(jwt().jwt(j -> j.claims(c -> c.putAll(
                                Map.of("email", "other@test.com", "name", "Other User"))))))
                .andExpect(status().isForbidden());
    }

    @Test
    void delete_Returns404_WhenPlantNotFound() throws Exception {
        mockMvc.perform(delete("/api/v1/plants/99999")
                        .with(jwt().jwt(j -> j.claims(c -> c.putAll(
                                Map.of("email", "owner@test.com", "name", "Test Owner"))))))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_Returns401_WhenNotAuthenticated() throws Exception {
        mockMvc.perform(delete("/api/v1/plants/1"))
                .andExpect(status().isUnauthorized());
    }
}
