package org.example.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.List;

public record CollectionRequest(
        @NotBlank String name,
        String description,
        LocalDate plantingDate,
        LocalDate harvestDate,
        Long speciesId,        // необов'язковий вид
        List<Long> plantIds    // рослини що входять до колекції
) {}
