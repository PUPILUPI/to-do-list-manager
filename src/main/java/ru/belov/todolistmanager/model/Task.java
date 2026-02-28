package ru.belov.todolistmanager.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class Task {
    private UUID id;
    private String title;
    private String description;
    private boolean completed;
}
