package org.example.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Завдання з догляду — захід прив'язаний до конкретної Колекції.
 * Тип визначає характер: WATERING (полив) або FERTILIZING (удобрення).
 */
@Entity
@Table(name = "care_tasks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CareTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "scheduled_at", nullable = false)
    private LocalDateTime scheduledAt;

    /** Тип догляду: WATERING — полив, FERTILIZING — удобрення */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CareTaskType type;

    /** Кожне завдання прив'язане до конкретної Колекції */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collection_id", nullable = false)
    private Collection collection;
}
