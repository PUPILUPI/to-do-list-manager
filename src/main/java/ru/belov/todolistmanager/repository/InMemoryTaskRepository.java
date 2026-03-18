package ru.belov.todolistmanager.repository;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import ru.belov.todolistmanager.model.Task;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 Базовый crud-репозиторий по тз
 */
@Primary
@Repository
public class InMemoryTaskRepository implements TaskRepository<Task> {

    private final Map<UUID, Task> storage = new ConcurrentHashMap<>();

    @PostConstruct
    public void initCache() {
        Task firstTask = Task.builder()
                .id(UUID.fromString("3f3a1a2c-2c2f-4f2a-8e7b-1d2c3b411111"))
                .title("Задача 2")
                .description("Описание задачи 2")
                .completed(false)
                .build();

        Task secondTask = Task.builder()
                .id(UUID.fromString("3f3a1a2c-2c2f-4f2a-8e7b-1d2c3bb22222"))
                .title("homeTask 1")
                .description("Выполнить домашнее задание по Spring")
                .completed(false)
                .build();

        storage.put(firstTask.getId(), firstTask);
        storage.put(secondTask.getId(), secondTask);
    }

    @Override
    public Task save(Task task) {
        storage.put(task.getId(), task);
        return storage.get(task.getId());
    }

    @Override
    public Optional<Task> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Task update(Task task) {
        storage.put(task.getId(), task);
        return task;
    }

    @Override
    public Task deleteById(UUID id) {
        return storage.remove(id);
    }

    @PreDestroy
    public void clearCache() {
        storage.clear();
    }
}
