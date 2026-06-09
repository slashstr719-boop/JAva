package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.CareTaskRequest;
import org.example.dto.CareTaskResponse;
import org.example.exception.ResourceNotFoundException;
import org.example.model.CareTask;
import org.example.model.CareTaskType;
import org.example.model.Collection;
import org.example.repository.CareTaskRepository;
import org.example.repository.CollectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CareTaskService {

    private final CareTaskRepository careTaskRepository;
    private final CollectionRepository collectionRepository;

    @Transactional(readOnly = true)
    public List<CareTaskResponse> getAll(Long collectionId, CareTaskType type) {
        List<CareTask> tasks;

        if (collectionId != null && type != null) {
            tasks = careTaskRepository.findByCollectionIdAndType(collectionId, type);
        } else if (collectionId != null) {
            tasks = careTaskRepository.findByCollectionId(collectionId);
        } else if (type != null) {
            tasks = careTaskRepository.findByType(type);
        } else {
            tasks = careTaskRepository.findAll();
        }

        return tasks.stream().map(this::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public CareTaskResponse getById(Long id) {
        return mapToResponse(findOrThrow(id));
    }

    @Transactional
    public CareTaskResponse create(CareTaskRequest request) {
        Collection collection = collectionRepository.findById(request.collectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Collection not found"));

        CareTask task = CareTask.builder()
                .name(request.name())
                .description(request.description())
                .scheduledAt(request.scheduledAt())
                .type(request.type())
                .collection(collection)
                .build();

        return mapToResponse(careTaskRepository.save(task));
    }

    @Transactional
    public void delete(Long id) {
        careTaskRepository.delete(findOrThrow(id));
    }

    // ---- helpers ----

    private CareTask findOrThrow(Long id) {
        return careTaskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CareTask not found"));
    }

    private CareTaskResponse mapToResponse(CareTask t) {
        return new CareTaskResponse(
                t.getId(),
                t.getName(),
                t.getDescription(),
                t.getScheduledAt(),
                t.getType(),
                t.getCollection().getId(),
                t.getCollection().getName()
        );
    }
}
