package org.example.repository;

import org.example.model.Plant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PlantRepository extends JpaRepository<Plant, Long> {
    List<Plant> findBySpeciesId(Long speciesId);

    @Query("SELECT p FROM Plant p WHERE (:year IS NULL OR p.plantedYear = :year)")
    List<Plant> findByFilters(@Param("year") Integer year);
}
