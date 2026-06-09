package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.CollectionRequest;
import org.example.dto.CollectionResponse;
import org.example.exception.ResourceNotFoundException;
import org.example.model.Plant;
import org.example.model.Species;
import org.example.model.Collection;
import org.example.repository.PlantRepository;
import org.example.repository.SpeciesRepository;
import org.example.repository.CollectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CollectionService {

    private final CollectionRepository collectionRepository;
    private final SpeciesRepository speciesRepository;
    private final PlantRepository plantRepository;

    @Transactional(readOnly = true)
    public List<CollectionResponse> getAll() {
        return collectionRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CollectionResponse getById(Long id) {
        return mapToResponse(findOrThrow(id));
    }

    @Transactional
    public CollectionResponse create(CollectionRequest request) {
        Species species = resolveSpecies(request.speciesId());

        List<Plant> plants = request.plantIds() != null
                ? plantRepository.findAllById(request.plantIds())
                : List.of();

        Collection collection = Collection.builder()
                .name(request.name())
                .description(request.description())
                .plantingDate(request.plantingDate())
                .harvestDate(request.harvestDate())
                .species(species)
                .plants(plants)
                .build();

        return mapToResponse(collectionRepository.save(collection));
    }

    @Transactional
    public CollectionResponse update(Long id, CollectionRequest request) {
        Collection collection = findOrThrow(id);

        collection.setName(request.name());
        collection.setDescription(request.description());
        collection.setPlantingDate(request.plantingDate());
        collection.setHarvestDate(request.harvestDate());
        collection.setSpecies(resolveSpecies(request.speciesId()));

        if (request.plantIds() != null) {
            collection.setPlants(plantRepository.findAllById(request.plantIds()));
        }

        return mapToResponse(collectionRepository.save(collection));
    }

    @Transactional
    public void delete(Long id) {
        collectionRepository.delete(findOrThrow(id));
    }

    // ---- helpers ----

    private Collection findOrThrow(Long id) {
        return collectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Collection not found"));
    }

    /** Вид необов'язковий: якщо speciesId == null, повертаємо null */
    private Species resolveSpecies(Long speciesId) {
        if (speciesId == null) return null;
        return speciesRepository.findById(speciesId)
                .orElseThrow(() -> new ResourceNotFoundException("Species not found"));
    }

    private CollectionResponse mapToResponse(Collection c) {
        return new CollectionResponse(
                c.getId(),
                c.getName(),
                c.getDescription(),
                c.getPlantingDate(),
                c.getHarvestDate(),
                c.getSpecies() != null ? c.getSpecies().getName() : null,
                c.getPlants().stream().map(Plant::getName).toList()
        );
    }
}
