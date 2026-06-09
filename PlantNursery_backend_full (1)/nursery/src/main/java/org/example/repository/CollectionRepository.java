package org.example.repository;

import org.example.model.Collection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CollectionRepository extends JpaRepository<Collection, Long> {

    List<Collection> findBySpeciesId(Long speciesId);

    /** Всі колекції без виду */
    List<Collection> findBySpeciesIsNull();

    /** Пошук за частиною назви (case-insensitive) */
    @Query("SELECT c FROM Collection c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Collection> findByNameContaining(@Param("name") String name);
}
