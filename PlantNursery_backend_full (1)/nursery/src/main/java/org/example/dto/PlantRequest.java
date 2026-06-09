package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PlantRequest(
        @NotBlank String name,
        String description,
        String photoUrl,
        Integer plantedYear,
        String bedLocation,
        @NotNull Long speciesId
) {}
