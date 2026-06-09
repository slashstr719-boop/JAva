package org.example.dto;

public record PlantResponse(
        Long id,
        String name,
        String description,
        String photoUrl,
        Integer plantedYear,
        String bedLocation,
        String speciesName,
        String ownerName
) {}
