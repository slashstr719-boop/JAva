package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.example.model.CareTaskType;

import java.time.LocalDateTime;

public record CareTaskRequest(
        @NotBlank String name,
        String description,
        @NotNull LocalDateTime scheduledAt,
        @NotNull CareTaskType type,          // WATERING або FERTILIZING
        @NotNull Long collectionId
) {}
