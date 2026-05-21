package ru.belov.todolistmanager.model;

import lombok.*;
import ru.belov.todolistmanager.validation.DueDateNotBeforeCreation;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Builder
@DueDateNotBeforeCreation
public class Task {
    private UUID id;
    private String title;
    private String description;
    private boolean completed;
    private LocalDateTime createdAt;
    private LocalDate dueDate;
    private Priority priority;
    private Set<String> tags;
}
