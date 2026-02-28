package ru.belov.todolistmanager.repository;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import ru.belov.todolistmanager.model.Task;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Primary
@Repository
public class InMemoryTaskRepository implements TaskRepository<Task> {

    private final Map<UUID, Task> storage = new ConcurrentHashMap<>();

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
    public void deleteById(UUID id) {
        storage.remove(id);
    }

}
