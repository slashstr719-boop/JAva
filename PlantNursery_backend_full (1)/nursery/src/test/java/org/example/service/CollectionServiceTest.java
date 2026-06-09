package org.example.service;

import org.example.dto.CollectionRequest;
import org.example.dto.CollectionResponse;
import org.example.exception.ResourceNotFoundException;
import org.example.model.Plant;
import org.example.model.Species;
import org.example.model.Collection;
import org.example.repository.PlantRepository;
import org.example.repository.SpeciesRepository;
import org.example.repository.CollectionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CollectionServiceTest {

    @Mock private CollectionRepository collectionRepository;
    @Mock private SpeciesRepository speciesRepository;
    @Mock private PlantRepository plantRepository;

    @InjectMocks
    private CollectionService collectionService;

    private Collection buildCollection(Long id, String name, Species species) {
        return Collection.builder()
                .id(id)
                .name(name)
                .description("Опис")
                .plantingDate(LocalDate.of(2025, 1, 1))
                .harvestDate(LocalDate.of(2025, 12, 31))
                .species(species)
                .plants(new ArrayList<>())
                .careTasks(new ArrayList<>())
                .build();
    }

    // ─── getAll ───────────────────────────────────────────────────

    @Test
    void getAll_ReturnsAllCollections() {
        Collection c1 = buildCollection(1L, "Весняна клумба", null);
        Collection c2 = buildCollection(2L, "Овочеві грядки", null);

        when(collectionRepository.findAll()).thenReturn(List.of(c1, c2));

        List<CollectionResponse> result = collectionService.getAll();

        assertEquals(2, result.size());
        assertEquals("Весняна клумба", result.get(0).name());
    }

    @Test
    void getAll_ReturnsEmptyList_WhenNoCollections() {
        when(collectionRepository.findAll()).thenReturn(List.of());

        List<CollectionResponse> result = collectionService.getAll();

        assertTrue(result.isEmpty());
    }

    // ─── getById ─────────────────────────────────────────────────

    @Test
    void getById_ReturnsCollection_WhenExists() {
        Collection collection = buildCollection(1L, "Весняна клумба", null);
        when(collectionRepository.findById(1L)).thenReturn(Optional.of(collection));

        CollectionResponse response = collectionService.getById(1L);

        assertNotNull(response);
        assertEquals("Весняна клумба", response.name());
        assertNull(response.speciesName()); // без виду
    }

    @Test
    void getById_ThrowsResourceNotFoundException_WhenNotFound() {
        when(collectionRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> collectionService.getById(999L));
    }

    // ─── create ─────────────────────────────────────────────────

    @Test
    void create_Success_WithoutSpeciesAndPlants() {
        CollectionRequest request = new CollectionRequest(
                "Нова колекція", "Опис",
                LocalDate.of(2025, 6, 1), LocalDate.of(2025, 9, 1),
                null, null);

        Collection saved = buildCollection(1L, "Нова колекція", null);
        when(collectionRepository.save(any(Collection.class))).thenReturn(saved);

        CollectionResponse response = collectionService.create(request);

        assertNotNull(response);
        assertEquals("Нова колекція", response.name());
        assertNull(response.speciesName());
        verify(speciesRepository, never()).findById(any());
    }

    @Test
    void create_Success_WithSpeciesAndPlants() {
        Species sp = Species.builder().id(1L).name("Троянди").build();
        Plant plant = Plant.builder().id(1L).name("Червона троянда")
                .owner(org.example.model.User.builder().id(1L).email("a@a.com").name("A").build())
                .species(sp).build();

        CollectionRequest request = new CollectionRequest(
                "З видом", "Опис",
                LocalDate.of(2025, 1, 1), LocalDate.of(2025, 6, 30),
                1L, List.of(1L));

        Collection saved = buildCollection(2L, "З видом", sp);
        saved.setPlants(List.of(plant));

        when(speciesRepository.findById(1L)).thenReturn(Optional.of(sp));
        when(plantRepository.findAllById(List.of(1L))).thenReturn(List.of(plant));
        when(collectionRepository.save(any(Collection.class))).thenReturn(saved);

        CollectionResponse response = collectionService.create(request);

        assertNotNull(response);
        assertEquals("Троянди", response.speciesName());
        assertEquals(1, response.plantNames().size());
        assertEquals("Червона троянда", response.plantNames().get(0));
    }

    @Test
    void create_ThrowsResourceNotFoundException_WhenSpeciesNotFound() {
        CollectionRequest request = new CollectionRequest(
                "Колекція", "Опис",
                LocalDate.of(2025, 1, 1), null,
                99L, null);

        when(speciesRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> collectionService.create(request));
        verify(collectionRepository, never()).save(any());
    }

    // ─── update ─────────────────────────────────────────────────

    @Test
    void update_Success_WhenCollectionExists() {
        Collection existing = buildCollection(1L, "Стара назва", null);
        CollectionRequest request = new CollectionRequest(
                "Нова назва", "Новий опис",
                LocalDate.of(2025, 3, 1), LocalDate.of(2025, 10, 1),
                null, null);

        when(collectionRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(collectionRepository.save(any(Collection.class))).thenAnswer(inv -> inv.getArgument(0));

        CollectionResponse response = collectionService.update(1L, request);

        assertEquals("Нова назва", response.name());
        assertEquals("Новий опис", response.description());
    }

    @Test
    void update_ThrowsResourceNotFoundException_WhenCollectionNotFound() {
        CollectionRequest request = new CollectionRequest(
                "Назва", "Опис", null, null, null, null);

        when(collectionRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> collectionService.update(999L, request));
    }

    // ─── delete ─────────────────────────────────────────────────

    @Test
    void delete_Success_WhenCollectionExists() {
        Collection collection = buildCollection(1L, "Колекція", null);
        when(collectionRepository.findById(1L)).thenReturn(Optional.of(collection));

        assertDoesNotThrow(() -> collectionService.delete(1L));
        verify(collectionRepository).delete(collection);
    }

    @Test
    void delete_ThrowsResourceNotFoundException_WhenNotFound() {
        when(collectionRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> collectionService.delete(404L));
        verify(collectionRepository, never()).delete(any());
    }
}
