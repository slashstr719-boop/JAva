package org.example.dto;

import java.time.LocalDate;
import java.util.List;

public record CollectionResponse(
        Long id,
        String name,
        String description,
        LocalDate plantingDate,
        LocalDate harvestDate,
        String speciesName,        // null якщо без виду
        List<String> plantNames
) {}
