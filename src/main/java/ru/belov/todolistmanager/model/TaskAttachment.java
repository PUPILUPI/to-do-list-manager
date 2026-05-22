package ru.belov.todolistmanager.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
public class TaskAttachment {

    private UUID id;

    private UUID taskId;

    private String fileName;

    private String storedFileName;

    private String contentType;

    private long size;

    private LocalDateTime uploadedAt;
}
