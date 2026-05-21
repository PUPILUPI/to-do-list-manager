package ru.belov.todolistmanager.dto;

import lombok.*;
import ru.belov.todolistmanager.model.Priority;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Getter
@Builder
@EqualsAndHashCode
public class TaskResponseDto {
    private UUID id;
    private String title;
    private String description;
    private boolean completed;
    private LocalDateTime createdAt;
    private LocalDate dueDate;
    private Priority priority;
    private Set<String> tags;
}
