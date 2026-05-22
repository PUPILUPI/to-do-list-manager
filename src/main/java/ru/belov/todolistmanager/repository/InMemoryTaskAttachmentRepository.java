package ru.belov.todolistmanager.repository;

import org.springframework.stereotype.Repository;
import ru.belov.todolistmanager.model.TaskAttachment;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryTaskAttachmentRepository implements TaskAttachmentRepository {

    private final Map<UUID, TaskAttachment> storage = new ConcurrentHashMap<>();

    @Override
    public TaskAttachment save(TaskAttachment attachment) {
        storage.put(attachment.getId(), attachment);
        return storage.get(attachment.getId());
    }

    @Override
    public Optional<TaskAttachment> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<TaskAttachment> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public TaskAttachment update(TaskAttachment attachment) {
        storage.put(attachment.getId(), attachment);
        return attachment;
    }

    @Override
    public TaskAttachment deleteById(UUID id) {
        return storage.remove(id);
    }

    @Override
    public List<TaskAttachment> findByTaskId(UUID taskId) {
        return storage.values().stream()
                .filter(a -> Objects.equals(a.getTaskId(), taskId))
                .toList();
    }
}
