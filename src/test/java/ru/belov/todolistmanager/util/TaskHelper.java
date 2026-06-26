package ru.belov.todolistmanager.util;

import ru.belov.todolistmanager.model.Task;
import ru.belov.todolistmanager.model.TaskAttachment;

import java.time.LocalDateTime;
import java.util.UUID;

public abstract class TaskHelper {

    public static TaskAttachment attachment(Task task, String fileName) {
        TaskAttachment attachment = new TaskAttachment();
        attachment.setId(UUID.randomUUID());
        attachment.setTask(task);
        attachment.setFileName(fileName);
        attachment.setStoredFileName("stored_" + fileName);
        attachment.setContentType("application/pdf");
        attachment.setSize(100L);
        attachment.setUploadedAt(LocalDateTime.now());

        return attachment;
    }
}
