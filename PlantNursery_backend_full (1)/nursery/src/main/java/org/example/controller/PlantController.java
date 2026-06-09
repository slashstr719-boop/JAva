package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.dto.PlantRequest;
import org.example.dto.PlantResponse;
import org.example.service.PlantService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

@RestController
@RequestMapping("/api/v1/plants")
@RequiredArgsConstructor
@Tag(name = "Plants API", description = "Управління рослинами розплідника")
public class PlantController {

    private final PlantService plantService;

    @Operation(summary = "Отримати всі рослини", description = "Повертає список рослин з можливістю фільтрації за роком висадки.")
    @ApiResponse(responseCode = "200", description = "Успішно отримано")
    @GetMapping
    public ResponseEntity<List<PlantResponse>> getAllPlants(
            @Parameter(description = "Рік висадки для фільтрації") @RequestParam(required = false) Integer year) {
        return ResponseEntity.ok(plantService.getAllPlants(year));
    }

    @Operation(summary = "Додати рослину", description = "Створює новий запис. Вимагає Bearer JWT токен.")
    @ApiResponse(responseCode = "201", description = "Рослину створено")
    @SecurityRequirement(name = "Bearer Authentication")
    @ApiResponse(responseCode = "401", description = "Неавторизовано")
    @PostMapping
    public ResponseEntity<PlantResponse> createPlant(
            @Valid @RequestBody PlantRequest request,
            @Parameter(hidden = true) JwtAuthenticationToken auth) {

        String userEmail = (String) auth.getTokenAttributes().get("email");
        String userName = (String) auth.getTokenAttributes().getOrDefault("name", "Unknown");

        PlantResponse response = plantService.createPlant(request, userEmail, userName);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Видалити рослину", description = "Видаляє запис за ID. Тільки для власника.")
    @ApiResponse(responseCode = "204", description = "Успішно видалено")
    @SecurityRequirement(name = "Bearer Authentication")
    @ApiResponse(responseCode = "403", description = "Доступ заборонено (не власник)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlant(
            @Parameter(description = "ID рослини") @PathVariable Long id,
            @Parameter(hidden = true) JwtAuthenticationToken auth) {

        String userEmail = (String) auth.getTokenAttributes().get("email");
        plantService.deletePlant(id, userEmail);

        return ResponseEntity.noContent().build();
    }
}
