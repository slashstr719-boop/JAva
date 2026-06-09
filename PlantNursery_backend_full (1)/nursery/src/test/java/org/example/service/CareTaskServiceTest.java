package org.example.service;

import org.example.dto.CareTaskRequest;
import org.example.dto.CareTaskResponse;
import org.example.exception.ResourceNotFoundException;
import org.example.model.CareTask;
import org.example.model.CareTaskType;
import org.example.model.Collection;
import org.example.repository.CareTaskRepository;
import org.example.repository.CollectionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CareTaskServiceTest {

    @Mock private CareTaskRepository careTaskRepository;
    @Mock private CollectionRepository collectionRepository;

    @InjectMocks
    private CareTaskService careTaskService;

    private Collection buildCollection(Long id) {
        return Collection.builder()
                .id(id)
                .name("Тестова колекція")
                .description("Опис")
                .plantingDate(LocalDate.of(2025, 1, 1))
                .harvestDate(LocalDate.of(2025, 12, 31))
                .plants(new ArrayList<>())
                .careTasks(new ArrayList<>())
                .build();
    }

    private CareTask buildCareTask(Long id, CareTaskType type, Collection collection) {
        return CareTask.builder()
                .id(id)
                .name("Тестове завдання")
                .description("Опис")
                .scheduledAt(LocalDateTime.of(2025, 3, 15, 10, 0))
                .type(type)
                .collection(collection)
                .build();
    }

    // ─── getAll ───────────────────────────────────────────────────

    @Test
    void getAll_ReturnsAllTasks_WhenNoFilters() {
        Collection col = buildCollection(1L);
        CareTask t1 = buildCareTask(1L, CareTaskType.WATERING, col);
        CareTask t2 = buildCareTask(2L, CareTaskType.FERTILIZING, col);

        when(careTaskRepository.findAll()).thenReturn(List.of(t1, t2));

        List<CareTaskResponse> result = careTaskService.getAll(null, null);

        assertEquals(2, result.size());
        verify(careTaskRepository).findAll();
        verify(careTaskRepository, never()).findByCollectionId(any());
    }

    @Test
    void getAll_FiltersByCollectionId_WhenOnlyCollectionIdProvided() {
        Collection col = buildCollection(1L);
        CareTask t = buildCareTask(1L, CareTaskType.WATERING, col);

        when(careTaskRepository.findByCollectionId(1L)).thenReturn(List.of(t));

        List<CareTaskResponse> result = careTaskService.getAll(1L, null);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).collectionId());
        verify(careTaskRepository).findByCollectionId(1L);
    }

    @Test
    void getAll_FiltersByType_WhenOnlyTypeProvided() {
        Collection col = buildCollection(1L);
        CareTask t = buildCareTask(1L, CareTaskType.FERTILIZING, col);

        when(careTaskRepository.findByType(CareTaskType.FERTILIZING)).thenReturn(List.of(t));

        List<CareTaskResponse> result = careTaskService.getAll(null, CareTaskType.FERTILIZING);

        assertEquals(1, result.size());
        assertEquals(CareTaskType.FERTILIZING, result.get(0).type());
    }

    @Test
    void getAll_FiltersByCollectionIdAndType_WhenBothProvided() {
        Collection col = buildCollection(1L);
        CareTask t = buildCareTask(1L, CareTaskType.WATERING, col);

        when(careTaskRepository.findByCollectionIdAndType(1L, CareTaskType.WATERING)).thenReturn(List.of(t));

        List<CareTaskResponse> result = careTaskService.getAll(1L, CareTaskType.WATERING);

        assertEquals(1, result.size());
        verify(careTaskRepository).findByCollectionIdAndType(1L, CareTaskType.WATERING);
    }

    // ─── getById ─────────────────────────────────────────────────

    @Test
    void getById_ReturnsTask_WhenExists() {
        Collection col = buildCollection(1L);
        CareTask t = buildCareTask(5L, CareTaskType.WATERING, col);

        when(careTaskRepository.findById(5L)).thenReturn(Optional.of(t));

        CareTaskResponse response = careTaskService.getById(5L);

        assertNotNull(response);
        assertEquals(5L, response.id());
        assertEquals("Тестове завдання", response.name());
    }

    @Test
    void getById_ThrowsResourceNotFoundException_WhenNotFound() {
        when(careTaskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> careTaskService.getById(999L));
    }

    // ─── create ─────────────────────────────────────────────────

    @Test
    void create_Success_WhenCollectionExists() {
        Collection col = buildCollection(1L);
        CareTaskRequest request = new CareTaskRequest(
                "Ранковий полив", "Полив на світанку",
                LocalDateTime.of(2025, 5, 1, 7, 0),
                CareTaskType.WATERING, 1L);

        when(collectionRepository.findById(1L)).thenReturn(Optional.of(col));
        when(careTaskRepository.save(any(CareTask.class))).thenAnswer(inv -> {
            CareTask saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        CareTaskResponse response = careTaskService.create(request);

        assertNotNull(response);
        assertEquals("Ранковий полив", response.name());
        assertEquals(CareTaskType.WATERING, response.type());
        verify(careTaskRepository).save(any(CareTask.class));
    }

    @Test
    void create_ThrowsResourceNotFoundException_WhenCollectionNotFound() {
        CareTaskRequest request = new CareTaskRequest(
                "Підживлення", "Опис",
                LocalDateTime.of(2025, 6, 1, 10, 0),
                CareTaskType.FERTILIZING, 99L);

        when(collectionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> careTaskService.create(request));
        verify(careTaskRepository, never()).save(any());
    }

    // ─── delete ─────────────────────────────────────────────────

    @Test
    void delete_Success_WhenTaskExists() {
        Collection col = buildCollection(1L);
        CareTask t = buildCareTask(3L, CareTaskType.WATERING, col);

        when(careTaskRepository.findById(3L)).thenReturn(Optional.of(t));

        assertDoesNotThrow(() -> careTaskService.delete(3L));
        verify(careTaskRepository).delete(t);
    }

    @Test
    void delete_ThrowsResourceNotFoundException_WhenTaskNotFound() {
        when(careTaskRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> careTaskService.delete(404L));
        verify(careTaskRepository, never()).delete(any());
    }
}
