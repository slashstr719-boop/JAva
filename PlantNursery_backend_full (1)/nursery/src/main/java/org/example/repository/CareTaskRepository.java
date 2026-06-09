package org.example.repository;

import org.example.model.CareTask;
import org.example.model.CareTaskType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CareTaskRepository extends JpaRepository<CareTask, Long> {

    /** Всі завдання конкретної колекції */
    List<CareTask> findByCollectionId(Long collectionId);

    /** Фільтр по типу догляду: полив або удобрення */
    List<CareTask> findByType(CareTaskType type);

    /** Комбінований фільтр */
    List<CareTask> findByCollectionIdAndType(Long collectionId, CareTaskType type);
}
