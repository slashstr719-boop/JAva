package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.dto.CollectionRequest;
import org.example.dto.CollectionResponse;
import org.example.service.CollectionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/collections")
@RequiredArgsConstructor
@Tag(name = "Collections API", description = "Управління колекціями рослин розплідника")
public class CollectionController {

    private final CollectionService collectionService;

    @Operation(summary = "Отримати всі колекції")
    @ApiResponse(responseCode = "200", description = "Успішно отримано")
    @GetMapping
    public ResponseEntity<List<CollectionResponse>> getAll() {
        return ResponseEntity.ok(collectionService.getAll());
    }

    @Operation(summary = "Отримати колекцію за ID")
    @ApiResponse(responseCode = "404", description = "Не знайдено")
    @GetMapping("/{id}")
    public ResponseEntity<CollectionResponse> getById(
            @Parameter(description = "ID колекції") @PathVariable Long id) {
        return ResponseEntity.ok(collectionService.getById(id));
    }

    @Operation(summary = "Створити колекцію", description = "Вид необов'язковий. Вимагає Bearer JWT.")
    @ApiResponse(responseCode = "201", description = "Створено")
    @ApiResponse(responseCode = "401", description = "Неавторизовано")
    @SecurityRequirement(name = "Bearer Authentication")
    @PostMapping
    public ResponseEntity<CollectionResponse> create(@Valid @RequestBody CollectionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(collectionService.create(request));
    }

    @Operation(summary = "Оновити колекцію")
    @ApiResponse(responseCode = "200", description = "Оновлено")
    @SecurityRequirement(name = "Bearer Authentication")
    @PutMapping("/{id}")
    public ResponseEntity<CollectionResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody CollectionRequest request) {
        return ResponseEntity.ok(collectionService.update(id, request));
    }

    @Operation(summary = "Видалити колекцію")
    @ApiResponse(responseCode = "204", description = "Видалено")
    @SecurityRequirement(name = "Bearer Authentication")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        collectionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
