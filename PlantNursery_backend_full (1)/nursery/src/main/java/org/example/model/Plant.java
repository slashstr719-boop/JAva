package org.example.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Рослина у розпліднику — конкретний саджанець/екземпляр,
 * що належить садівнику та віднесений до певного виду (Species).
 */
@Entity
@Table(name = "plants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Plant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "photo_url")
    private String photoUrl;

    /** Рік висадки рослини */
    @Column(name = "planted_year")
    private Integer plantedYear;

    /** Розташування у розпліднику — грядка / теплиця / секція */
    @Column(name = "bed_location")
    private String bedLocation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "species_id")
    private Species species;
}
