package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.PlantRequest;
import org.example.dto.PlantResponse;
import org.example.exception.ResourceNotFoundException;
import org.example.model.Plant;
import org.example.model.Species;
import org.example.model.User;
import org.example.repository.PlantRepository;
import org.example.repository.SpeciesRepository;
import org.example.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlantService {

    private final PlantRepository plantRepository;
    private final SpeciesRepository speciesRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<PlantResponse> getAllPlants(Integer year) {
        return plantRepository.findByFilters(year).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public PlantResponse createPlant(PlantRequest request, String userEmail, String userName) {
        // Якщо користувач логіниться вперше - створюємо його в базі
        User owner = userRepository.findByEmail(userEmail)
                .orElseGet(() -> userRepository.save(User.builder()
                        .email(userEmail)
                        .name(userName)
                        .build()));

        Species species = speciesRepository.findById(request.speciesId())
                .orElseThrow(() -> new ResourceNotFoundException("Species not found"));

        Plant plant = Plant.builder()
                .name(request.name())
                .description(request.description())
                .photoUrl(request.photoUrl())
                .plantedYear(request.plantedYear())
                .bedLocation(request.bedLocation())
                .owner(owner)
                .species(species)
                .build();

        return mapToResponse(plantRepository.save(plant));
    }

    @Transactional
    public void deletePlant(Long plantId, String userEmail) {
        Plant plant = plantRepository.findById(plantId)
                .orElseThrow(() -> new ResourceNotFoundException("Plant not found"));

        if (!plant.getOwner().getEmail().equals(userEmail)) {
            throw new AccessDeniedException("You can only delete your own plants");
        }

        plantRepository.delete(plant);
    }

    // Ручний маппер. Для великих проектів краще юзати MapStruct.
    private PlantResponse mapToResponse(Plant plant) {
        return new PlantResponse(
                plant.getId(),
                plant.getName(),
                plant.getDescription(),
                plant.getPhotoUrl(),
                plant.getPlantedYear(),
                plant.getBedLocation(),
                plant.getSpecies() != null ? plant.getSpecies().getName() : null,
                plant.getOwner().getName()
        );
    }
}
