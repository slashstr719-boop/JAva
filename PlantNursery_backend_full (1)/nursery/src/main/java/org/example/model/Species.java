package org.example.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

/**
 * Вид рослини — наприклад "Троянда", "Томат", "Хвойні".
 * Використовується для класифікації рослин у розпліднику.
 */
@Entity
@Table(name = "species")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Species {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @OneToMany(mappedBy = "species")
    private List<Plant> plants;
}
