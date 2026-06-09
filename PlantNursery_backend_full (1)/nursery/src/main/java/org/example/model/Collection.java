package org.example.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Колекція — тематична добірка рослин (наприклад "Весняна клумба",
 * "Овочеві грядки 2025"). Вид (Species) є необов'язковим.
 */
@Entity
@Table(name = "collections")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Collection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    /** Дата висадки колекції */
    @Column(name = "planting_date")
    private LocalDate plantingDate;

    /** Очікувана дата збору врожаю / завершення сезону */
    @Column(name = "harvest_date")
    private LocalDate harvestDate;

    /** Вид необов'язковий — можна прив'язати або залишити null */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "species_id")
    private Species species;

    /** Рослини що входять до цієї колекції */
    @ManyToMany
    @JoinTable(
            name = "collection_plants",
            joinColumns = @JoinColumn(name = "collection_id"),
            inverseJoinColumns = @JoinColumn(name = "plant_id")
    )
    @Builder.Default
    private List<Plant> plants = new ArrayList<>();

    /** Завдання з догляду прив'язані до цієї колекції */
    @OneToMany(mappedBy = "collection", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CareTask> careTasks = new ArrayList<>();
}
