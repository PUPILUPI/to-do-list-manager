package ru.belov.todolistmanager.repository;

import lombok.RequiredArgsConstructor;
import ru.belov.todolistmanager.model.Task;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 stub crud-репозиторий по тз
 */
@RequiredArgsConstructor
public class StubTaskRepository implements TaskRepository<Task>{
    private final List<Task> tasks;


    @Override
    public Task save(Task task) {
        return task;
    }

    @Override
    public Optional<Task> findById(UUID id) {
        return tasks.stream().findFirst();
    }

    @Override
    public List<Task> findAll() {
        return List.copyOf(tasks);
    }

    @Override
    public Task update(Task task) {
        return task;
    }

    @Override
    public Task deleteById(UUID id) {
        return null;
    }

}
