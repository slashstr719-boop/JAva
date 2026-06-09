package org.example.service;

import org.example.dto.PlantRequest;
import org.example.dto.PlantResponse;
import org.example.exception.ResourceNotFoundException;
import org.example.model.Plant;
import org.example.model.Species;
import org.example.model.User;
import org.example.repository.PlantRepository;
import org.example.repository.SpeciesRepository;
import org.example.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlantServiceTest {

    @Mock private PlantRepository plantRepository;
    @Mock private SpeciesRepository speciesRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private PlantService plantService;

    // getAllPlants

    @Test
    void getAllPlants_ReturnsEmptyList_WhenNoPlants() {
        when(plantRepository.findByFilters(null)).thenReturn(List.of());
        List<PlantResponse> result = plantService.getAllPlants(null);
        assertTrue(result.isEmpty());
        verify(plantRepository).findByFilters(null);
    }

    @Test
    void getAllPlants_FiltersByYear_WhenYearProvided() {
        User user = User.builder().id(1L).email("a@a.com").name("A").build();
        Species sp = Species.builder().id(1L).name("Троянди").build();
        Plant plant = Plant.builder()
                .id(1L).name("Червона троянда").description("Опис")
                .photoUrl("url").plantedYear(2020).bedLocation("Грядка 3")
                .owner(user).species(sp).build();
        when(plantRepository.findByFilters(2020)).thenReturn(List.of(plant));
        List<PlantResponse> result = plantService.getAllPlants(2020);
        assertEquals(1, result.size());
        assertEquals(2020, result.get(0).plantedYear());
    }

    // createPlant — позитивні

    @Test
    void createPlant_Success_WhenUserExists() {
        PlantRequest request = new PlantRequest("Червона троянда", "Кущова троянда", "url", 2020, "Грядка 3", 1L);
        String email = "test@gmail.com";
        String name  = "Test User";
        User user     = User.builder().id(1L).email(email).name(name).build();
        Species species = Species.builder().id(1L).name("Троянди").build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(speciesRepository.findById(1L)).thenReturn(Optional.of(species));
        when(plantRepository.save(any(Plant.class))).thenAnswer(inv -> {
            Plant saved = inv.getArgument(0);
            saved.setId(100L);
            return saved;
        });

        PlantResponse response = plantService.createPlant(request, email, name);

        assertNotNull(response);
        assertEquals("Червона троянда", response.name());
        assertEquals("Троянди", response.speciesName());
        verify(plantRepository, times(1)).save(any(Plant.class));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createPlant_CreatesNewUser_WhenUserNotFound() {
        PlantRequest request = new PlantRequest("Томат Черрі", "Опис", "url", 2025, "Теплиця 1", 1L);
        String email = "new@gmail.com";
        String name  = "New User";
        User newUser  = User.builder().id(2L).email(email).name(name).build();
        Species sp  = Species.builder().id(1L).name("Овочі").build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(newUser);
        when(speciesRepository.findById(1L)).thenReturn(Optional.of(sp));
        when(plantRepository.save(any(Plant.class))).thenAnswer(inv -> {
            Plant saved = inv.getArgument(0);
            saved.setId(200L);
            return saved;
        });

        PlantResponse response = plantService.createPlant(request, email, name);

        assertNotNull(response);
        assertEquals("New User", response.ownerName());
        verify(userRepository, times(1)).save(any(User.class));
    }

    // createPlant — негативні

    @Test
    void createPlant_ThrowsResourceNotFoundException_WhenSpeciesNotFound() {
        PlantRequest request = new PlantRequest("Троянда", "Опис", "url", 2020, "Грядка 3", 99L);
        String email = "test@gmail.com";
        User user = User.builder().id(1L).email(email).name("User").build();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(speciesRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> plantService.createPlant(request, email, "User"));
        verify(plantRepository, never()).save(any());
    }

    // deletePlant — позитивні

    @Test
    void deletePlant_Success_WhenOwnerDeletes() {
        String email = "owner@gmail.com";
        User owner = User.builder().id(1L).email(email).name("Owner").build();
        Plant plant = Plant.builder().id(1L).name("Троянда").owner(owner).build();

        when(plantRepository.findById(1L)).thenReturn(Optional.of(plant));

        assertDoesNotThrow(() -> plantService.deletePlant(1L, email));
        verify(plantRepository, times(1)).delete(plant);
    }

    // deletePlant — негативні

    @Test
    void deletePlant_ThrowsAccessDeniedException_WhenNotOwner() {
        User owner = User.builder().id(1L).email("owner@gmail.com").name("Owner").build();
        Plant plant = Plant.builder().id(1L).name("Троянда").owner(owner).build();

        when(plantRepository.findById(1L)).thenReturn(Optional.of(plant));

        assertThrows(AccessDeniedException.class,
                () -> plantService.deletePlant(1L, "other@gmail.com"));
        verify(plantRepository, never()).delete(any());
    }

    @Test
    void deletePlant_ThrowsResourceNotFoundException_WhenPlantNotFound() {
        when(plantRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> plantService.deletePlant(999L, "any@gmail.com"));
        verify(plantRepository, never()).delete(any());
    }
}
