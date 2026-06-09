package org.example.dto;

import org.example.model.CareTaskType;

import java.time.LocalDateTime;

public record CareTaskResponse(
        Long id,
        String name,
        String description,
        LocalDateTime scheduledAt,
        CareTaskType type,
        Long collectionId,
        String collectionName
) {}
