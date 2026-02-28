package ru.belov.todolistmanager.repository;

import ru.belov.todolistmanager.model.Task;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepository <T extends Task> {

    /**
     * Создать новую задачу
     */
    T save(T task);

    /**
     * Получить задачу по ID
     */
    Optional<T> findById(UUID id);

    /**
     * Получить все задачи
     */
    List<T> findAll();

    /**
     * Обновить существующую задачу
     * (можно реализовать через save, если id совпадает)
     */
    T update(T task);

    /**
     * Удалить задачу по ID
     */
    void deleteById(UUID id);

}
