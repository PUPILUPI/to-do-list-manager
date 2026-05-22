package ru.belov.todolistmanager.repository;

import ru.belov.todolistmanager.model.TaskAttachment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskAttachmentRepository {
    TaskAttachment save(TaskAttachment attachment);

    Optional<TaskAttachment> findById(UUID id);

    List<TaskAttachment> findAll();

    TaskAttachment update(TaskAttachment attachment);

    TaskAttachment deleteById(UUID id);

    List<TaskAttachment> findByTaskId(UUID taskId);
}
