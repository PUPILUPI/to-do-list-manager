package ru.belov.todolistmanager.model;

import lombok.*;

import java.util.UUID;

@Getter
@Setter
@Builder
public class Task {
    private UUID id;
    private String title;
    private String description;
    private boolean completed;
}
