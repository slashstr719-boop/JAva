package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.dto.CareTaskRequest;
import org.example.dto.CareTaskResponse;
import org.example.model.CareTaskType;
import org.example.service.CareTaskService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/care-tasks")
@RequiredArgsConstructor
@Tag(name = "CareTasks API", description = "Управління завданнями з догляду (WATERING / FERTILIZING)")
public class CareTaskController {

    private final CareTaskService careTaskService;

    @Operation(
            summary = "Отримати всі завдання з догляду",
            description = "Можна фільтрувати за collectionId та/або типом (WATERING, FERTILIZING)"
    )
    @GetMapping
    public ResponseEntity<List<CareTaskResponse>> getAll(
            @Parameter(description = "ID колекції") @RequestParam(required = false) Long collectionId,
            @Parameter(description = "Тип: WATERING або FERTILIZING") @RequestParam(required = false) CareTaskType type) {
        return ResponseEntity.ok(careTaskService.getAll(collectionId, type));
    }

    @Operation(summary = "Отримати завдання за ID")
    @ApiResponse(responseCode = "404", description = "Не знайдено")
    @GetMapping("/{id}")
    public ResponseEntity<CareTaskResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(careTaskService.getById(id));
    }

    @Operation(summary = "Створити завдання з догляду", description = "Вимагає Bearer JWT.")
    @ApiResponse(responseCode = "201", description = "Створено")
    @ApiResponse(responseCode = "401", description = "Неавторизовано")
    @SecurityRequirement(name = "Bearer Authentication")
    @PostMapping
    public ResponseEntity<CareTaskResponse> create(@Valid @RequestBody CareTaskRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(careTaskService.create(request));
    }

    @Operation(summary = "Видалити завдання")
    @ApiResponse(responseCode = "204", description = "Видалено")
    @SecurityRequirement(name = "Bearer Authentication")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        careTaskService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
